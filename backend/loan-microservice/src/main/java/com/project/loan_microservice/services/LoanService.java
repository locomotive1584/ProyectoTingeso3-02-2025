package com.project.loan_microservice.services;

import com.project.loan_microservice.entities.LoanEntity;
import com.project.loan_microservice.models.Client;
import com.project.loan_microservice.models.Unit;
import com.project.loan_microservice.repositories.DevolutionRepository;
import com.project.loan_microservice.repositories.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.project.loan_microservice.models.Tool;

import com.project.loan_microservice.entities.LoanEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    @Autowired
    LoanRepository loanRepository;

    @Autowired
    RestTemplate restTemplate;

    String toolUrl = "http://TOOL-MS/tools";
    String clientUrl = "http://CLIENT-MS/clients";
    String unitUrl = "http://TOOL-MS/units";
    String movementsUrl = "http://KARDEX-MS/movements";
    String kardexUrl = "http://KARDEX-MS/kardex";
    @Autowired
    private DevolutionRepository devolutionRepository;

    public List<LoanEntity> getLoans() { return loanRepository.findAll(); }

    public LoanEntity getLoanById(long id) { return loanRepository.findById(id); }

    public List<LoanEntity> getLoanByClientId(long id) {return loanRepository.findAllByClientId(id); }

    public List<LoanEntity> getLoanByUnitId(long id) {return loanRepository.findAllByUnitId(id); }

    public List<LoanEntity> getLoanByToolId(long id) {return loanRepository.findByToolId(id); }

    public List<LoanEntity> getLoanByInitialDateBetween(LocalDate date1, LocalDate date2) {return loanRepository.findByInitialDateBetween(date1, date2); }

    public List<LoanEntity> getLoanByInitialDateAfter(LocalDate date) {return loanRepository.findByInitialDateAfter(date); }

    public List<LoanEntity> getLoanByInitialDateBefore(LocalDate date) {return loanRepository.findByInitialDateBefore(date); }

    public LoanEntity addLoan(LoanEntity loan) throws Exception{

        log.debug("Iniciando addLoan con préstamo: {}", loan);


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken)) {
            log.error("No se encontró token de autenticación");
            throw new Exception("No authentication token found");
        }
        Jwt jwt = ((JwtAuthenticationToken) auth).getToken();
        String token = jwt.getTokenValue();
        log.debug("Token obtenido");

        // Create HttpHeaders with Bearer token for all downstream calls
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);


        Boolean clientExists = restTemplate.exchange(
                clientUrl + "/clientExist/" + loan.getClientId(),
                HttpMethod.GET,
                entity,
                Boolean.class
        ).getBody();

        Boolean toolExists = restTemplate.exchange(
                toolUrl + "/toolExist/" + loan.getToolId(),
                HttpMethod.GET,
                entity,
                Boolean.class
        ).getBody();

        if (Boolean.FALSE.equals(clientExists) || Boolean.FALSE.equals(toolExists)) {
            throw new Exception("Cliente o herramienta no existe");
        }

        Unit unit = restTemplate.exchange(
                unitUrl + "/" + loan.getUnitId(),
                HttpMethod.GET,
                entity,
                Unit.class
        ).getBody();

        if (unit == null){
            throw new Exception("Unidad innexistente");
        }

        if (!unit.getState().equals("disponible")){
            throw new Exception("Unidad no disponible");
        }

        if(!clientExists || !toolExists) {
            throw new Exception("Cliente o herramienta nulas");
        }

        Boolean isActive = restTemplate.exchange(
                clientUrl + "/isActiveQuery/" + loan.getClientId(),
                HttpMethod.GET,
                entity,
                Boolean.class
        ).getBody();

        if (Boolean.FALSE.equals(isActive)) {
            // El cliente no está activo: lanzar excepción o manejar según reglas de negocio
            throw new Exception("El cliente no está activo");
        }

        LocalDate today = LocalDate.now();
        List<LoanEntity> prestamosVencidos = loanRepository.findByClientIdAndAgreedDateBefore(loan.getClientId(), today);

        if (!prestamosVencidos.isEmpty()) {
            restTemplate.exchange(
                    clientUrl + "/changeActiveState/" + loan.getClientId() + "/false",
                    HttpMethod.POST,
                    entity,
                    Void.class
            );
            throw new Exception("Cliente tiene préstamos vencidos. No puede solicitar más herramientas.");
        }
        if(loan.getAgreedDate().isBefore(loan.getInitialDate())) {
            throw new Exception("Fecha de entrega es anterior a la fecha inicial");
        }

        Boolean hasStock = restTemplate.exchange(
                toolUrl + "/hasStock/" + loan.getToolId(),
                HttpMethod.GET,
                entity,
                Boolean.class
        ).getBody();

        if (Boolean.FALSE.equals(hasStock)) {
            throw new Exception("Stock insuficiente para la herramienta");
        }

        unit.setState("prestada");
        HttpEntity<Unit> unitUpdateEntity = new HttpEntity<>(unit, headers);
        restTemplate.exchange(
                unitUrl + "/",
                HttpMethod.PUT,
                unitUpdateEntity,
                Void.class
        );


        restTemplate.exchange(
                toolUrl + "/" + loan.getToolId() + "/minusOneStock",
                HttpMethod.PUT,
                entity,  // entity es HttpEntity<?> con headers pero sin body
                Void.class
        );

        restTemplate.exchange(
                kardexUrl + "/oneLoan/" + loan.getToolId() + "/" + LocalDate.now(),
                HttpMethod.POST,
                entity,
                Void.class
        );

        LoanEntity savedLoan = loanRepository.save(loan);

        return savedLoan;
    }

    public void deleteAll(){
        loanRepository.deleteAll();
    }

    public List<LoanEntity> getActiveLoans() {
        List<LoanEntity> allLoans = loanRepository.findAll();
        return allLoans.stream()
                .filter(loan -> !devolutionRepository.existsByLoanId(loan.getId()))
                .collect(Collectors.toList());
    }
}

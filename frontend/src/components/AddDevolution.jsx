import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import Box from "@mui/material/Box";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import FormControl from "@mui/material/FormControl";
import Autocomplete from "@mui/material/Autocomplete";
import CircularProgress from "@mui/material/CircularProgress";
import SaveIcon from "@mui/icons-material/Save";
import loanService from "../services/loan.service";
import clientService from "../services/client.service";
import toolService from "../services/tool.service";
import devolutionService from "../services/devolution.service";

export const AddDevolution = () => {
    const [selectedLoan, setSelectedLoan] = useState(null);
    const [devolutionDate, setDevolutionDate] = useState("");
    const [loans, setLoans] = useState([]);
    const [loadingLoans, setLoadingLoans] = useState(false);
    const [clients, setClients] = useState({}); // Mapa de id a cliente
    const [tools, setTools] = useState({});     // Mapa de id a herramienta
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    // Cargar préstamos activos
    useEffect(() => {
        setLoadingLoans(true);
        loanService.getActive()
            .then(async (response) => {
                const activeLoans = response.data;
                setLoans(activeLoans);

                // Obtener datos de clientes y herramientas únicos
                const clientIds = [...new Set(activeLoans.map(loan => loan.clientId))];
                const toolIds = [...new Set(activeLoans.map(loan => loan.toolId))];

                const clientPromises = clientIds.map(id => 
                    clientService.get(id).then(res => ({ id, data: res.data }))
                );
                const toolPromises = toolIds.map(id => 
                    toolService.get(id).then(res => ({ id, data: res.data }))
                );

                const [clientResults, toolResults] = await Promise.all([
                    Promise.all(clientPromises),
                    Promise.all(toolPromises)
                ]);

                const clientMap = {};
                clientResults.forEach(({ id, data }) => clientMap[id] = data);

                const toolMap = {};
                toolResults.forEach(({ id, data }) => toolMap[id] = data);

                setClients(clientMap);
                setTools(toolMap);
            })
            .catch(error => {
                console.error("Error al cargar préstamos activos", error);
                alert("No se pudieron cargar los préstamos activos");
            })
            .finally(() => setLoadingLoans(false));
    }, []);

    const saveDevolution = (e) => {
        e.preventDefault();

        if (!selectedLoan) {
            alert("Por favor seleccione un préstamo");
            return;
        }

        setLoading(true);
        const loanId = selectedLoan.id;

        // Enviar solo el ID del préstamo (como número)
        devolutionService.create(loanId)
            .then((response) => {
                alert("Devolución registrada exitosamente");
                navigate("/devolution/list");
            })
            .catch((error) => {
                console.error("Error al crear devolución", error);
                let mensaje = "Error al crear la devolución";
                if (error.response) {
                    mensaje = typeof error.response.data === 'string' 
                        ? error.response.data 
                        : error.response.data?.message || JSON.stringify(error.response.data);
                }
                alert(mensaje);
            })
            .finally(() => setLoading(false));
    };

    // Función para obtener el texto a mostrar en el Autocomplete
    const getLoanLabel = (loan) => {
        if (!loan) return "";
        const client = clients[loan.clientId];
        const tool = tools[loan.toolId];
        const clientInfo = client ? `${client.name} (${client.rut})` : "Cargando...";
        const toolInfo = tool ? tool.name : "Cargando...";
        return `Préstamo #${loan.id} - Cliente: ${clientInfo} - Herramienta: ${toolInfo}`;
    };

    return (
        <Box
            display="flex"
            flexDirection="column"
            alignItems="center"
            justifyContent="center"
            sx={{ p: 3 }}
        >
            <h3>Registrar Devolución</h3>
            <hr />
            <Box component="form" sx={{ width: '100%', maxWidth: 500 }}>
                <FormControl fullWidth sx={{ mb: 2 }}>
                    <Autocomplete
                        options={loans}
                        loading={loadingLoans}
                        value={selectedLoan}
                        onChange={(event, newValue) => setSelectedLoan(newValue)}
                        getOptionLabel={getLoanLabel}
                        renderInput={(params) => (
                            <TextField
                                {...params}
                                label="Préstamo activo"
                                required
                                placeholder="Seleccione un préstamo"
                                InputProps={{
                                    ...params.InputProps,
                                    endAdornment: (
                                        <>
                                            {loadingLoans ? <CircularProgress color="inherit" size={20} /> : null}
                                            {params.InputProps.endAdornment}
                                        </>
                                    ),
                                }}
                            />
                        )}
                    />
                </FormControl>

                <FormControl fullWidth sx={{ mb: 3 }}>
                    <TextField
                        label="Fecha de Devolución (Opcional)"
                        type="date"
                        value={devolutionDate}
                        onChange={(e) => setDevolutionDate(e.target.value)}
                        InputLabelProps={{ shrink: true }}
                        helperText="Si se omite, se usará la fecha actual"
                    />
                </FormControl>

                <FormControl>
                    <Button
                        variant="contained"
                        color="primary"
                        onClick={saveDevolution}
                        startIcon={<SaveIcon />}
                        disabled={!selectedLoan || loading}
                    >
                        Registrar Devolución
                    </Button>
                </FormControl>
            </Box>
            <hr style={{ width: '100%', margin: '20px 0' }} />
            <Link to="/devolution/list" style={{ textDecoration: 'none' }}>
                <Button variant="outlined" color="primary">
                    Volver a la Lista
                </Button>
            </Link>
        </Box>
    );
};
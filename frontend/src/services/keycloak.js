import Keycloak from 'keycloak-js';

// Configuración del cliente frontend en Keycloak
const keycloak = new Keycloak({ 
  url: 'http://localhost:8180',       // URL de tu Keycloak
  realm: 'tingeso-realm',                 // El realm que creaste (ej. 'mi-empresa')
  clientId: 'sisgr-frontend',           // Client ID del frontend
});

export default keycloak;
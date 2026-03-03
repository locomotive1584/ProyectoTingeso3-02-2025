
/*
import axios from "axios";
import keycloak from "./services/keycloak";

const Evaluacion1BackendServer= import.meta.env.VITE_EVALUACION1TINGESO_BACKEND_SERVER;
const Evaluacion1BackendPort= import.meta.env.VITE_EVALUACION1TINGESO_BACKEND_PORT;

console.log(Evaluacion1BackendServer);
console.log(Evaluacion1BackendPort);

const api = axios.create({
    baseURL: `http://${Evaluacion1BackendServer}:${Evaluacion1BackendPort}`,
    headers: {
        'Content-Type': 'application/json'
    }
});



api.interceptors.request.use(async (config) => {
  if (keycloak.authenticated) {
    await keycloak.updateToken(30);
    config.headers.Authorization = `Bearer ${keycloak.token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

const instance = api;

instance.interceptors.request.use(
  (config) => {
    if (keycloak && keycloak.token) {
      config.headers.Authorization = `Bearer ${keycloak.token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);
  
export default { api, instance };*/

import axios from 'axios';
import keycloak from './services/keycloak';

const api = axios.create({
  baseURL: 'http://localhost:8081',
  withCredentials: true
});

api.interceptors.request.use(
  (config) => {
    if (keycloak && keycloak.token) {
      config.headers.Authorization = `Bearer ${keycloak.token}`;
      config.withCredentials = true;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

export default api;
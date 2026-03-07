// src/services/devolution.service.js
import httpDevolution from '../http-common';

export const getAll = () => {
    return httpDevolution.get('/devolutions/');
}

export const create = (data) => {
    return httpDevolution.post('/devolutions/', data);
}

export const get = id => {
    return httpDevolution.get('/devolutions/${id}');
}

export const getCost = id => {
    return httpDevolution.get('/devolutions/cost/${id}');
}

export const deleteAll = () => {
    return httpDevolution.delete('/devolutions/del/all');
}



export default {getAll, create, get, getCost, deleteAll}
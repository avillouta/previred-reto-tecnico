import axios from 'axios';
import { IPersona, IPersonaCreate } from '../types/persona';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const api = axios.create({ baseURL: API_URL });

export async function listPersons(): Promise<IPersona[]> {
  const response = await api.get<IPersona[]>('/persons');
  return response.data;
}

export async function createPersona(data: IPersonaCreate) {
  try {
    const response = await api.post<IPersona>('/persons', data);
    // Devuelve el objeto de respuesta para que el formulario pueda leer el código 201/202 y el body
    return response; 
  } catch (error) {
    // Maneja específicamente el 202 que Spring Boot lanza como excepción aquí si la BD está caída
    if (axios.isAxiosError(error) && error.response && error.response.status === 202) {
      return error.response; // Devuelve el 202 para manejar el estado 'STAGED' en el formulario
    }
    throw error;
  }
}

export async function updatePersona(id: number, data: IPersonaUpdate) {
    const response = await api.put<IPersona>(`/persons/${id}`, data);
    return response.data;
}

export async function deletePersona(id: number): Promise<void> {
    await api.delete(`/persons/${id}`);
}
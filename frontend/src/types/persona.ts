export interface IPersona {
  id: number;
  rut: string;
  nombre: string;
  apellido: string;
  fechaNacimiento: string;
  edad: number | null;
  calle: string;
  comuna: string;
  region: string;
  status: 'OK' | 'STAGED';
}

export type IPersonaCreate = Omit<IPersona, 'edad' | 'status'>;
export type IPersonaUpdate = Omit<IPersona, 'id' | 'rut' | 'edad' | 'status'>;
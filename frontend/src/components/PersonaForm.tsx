import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createPersona } from '../lib/api';
import { rutValidator } from '../lib/rut';
import axios from 'axios';

const schema = z.object({
  rut: z.string().min(3, 'RUT es obligatorio').refine(rutValidator, 'RUT inválido.'),
  nombre: z.string().min(1, 'Nombre es obligatorio'),
  apellido: z.string().min(1, 'Apellido es obligatorio'),
  fechaNacimiento: z.string().refine((val) => new Date(val) < new Date(), 'Debe ser una fecha pasada.'),
  calle: z.string().min(1, 'Calle es obligatoria'),
  comuna: z.string().min(1, 'Comuna es obligatoria'),
  region: z.string().min(1, 'Región es obligatoria'),
});

type FormValues = z.infer<typeof schema>;

export default function PersonaForm(){
    const queryClient = useQueryClient();
    const { register, handleSubmit, formState: { errors, isSubmitting }, reset, setError } = useForm<FormValues>({ resolver: zodResolver(schema) });
    const [toast, setToast] = useState<string | null>(null);

    const mutation = useMutation({
        mutationFn: createPersona,
        onSuccess: (response) => {
            queryClient.invalidateQueries({ queryKey: ['persons'] });
            reset();
            const staged = response.status === 202; 
            setToast(staged ? 'Guardado en staging (se sincroniza cuando la BD esté disponible)' : 'Persona creada correctamente');
            setTimeout(()=> setToast(null), 3000);
        },
        onError: (error: any) => {
            if (axios.isAxiosError(error) && error.response) {                
                if (error.response.status === 409) {
                    setError('rut', { type: 'manual', message: error.response.data.details });
                } else {                    
                    const errorMessage = error.response.data?.details || error.message;
                    setToast('Error: ' + errorMessage);
                    setTimeout(()=> setToast(null), 4000);
                }
            } else {
                setToast('Error: ' + (error.message || 'Error inesperado'));
                setTimeout(()=> setToast(null), 4000);
            }
        }
    });

    const onSubmit = (data: FormValues) => {
        mutation.mutate(data);
    };

    return (
        <>
            <form onSubmit={handleSubmit(onSubmit)} className="form-grid">
                <label className="full">RUT
                  <input placeholder="12.345.678-5" {...register('rut')} className={errors.rut ? 'error' : ''} />
                  {errors.rut && <span className="error">{errors.rut.message}</span>}
                </label>
                <label>Nombre
                  <input placeholder="Ana" {...register('nombre')} className={errors.nombre ? 'error' : ''} />
                  {errors.nombre && <span className="error">{errors.nombre.message}</span>}
                </label>
                <label>Apellido
                  <input placeholder="Pérez" {...register('apellido')} className={errors.apellido ? 'error' : ''} />
                  {errors.apellido && <span className="error">{errors.apellido.message}</span>}
                </label>
                <label>Fecha Nacimiento
                    <input type="date" min="1900-01-01" {...register('fechaNacimiento')} className={errors.fechaNacimiento ? 'error' : ''} /> 
                    {errors.fechaNacimiento && <span className="error">{errors.fechaNacimiento.message}</span>}
                </label>                
                <label className="full">Calle
                  <input placeholder="Av. Siempre Viva 123" {...register('calle')} className={errors.calle ? 'error' : ''} />
                  {errors.calle && <span className="error">{errors.calle.message}</span>}
                </label>
                <label>Comuna
                  <input placeholder="Ñuñoa" {...register('comuna')} className={errors.comuna ? 'error' : ''} />
                  {errors.comuna && <span className="error">{errors.comuna.message}</span>}
                </label>
                <label>Región
                  <input placeholder="RM" {...register('region')} className={errors.region ? 'error' : ''} />
                  {errors.region && <span className="error">{errors.region.message}</span>}
                </label>
                <div className="full" style={{display:'flex', gap:10, alignItems:'center'}}>                  
                  <button className="btn" type="submit" disabled={mutation.isPending || isSubmitting}>
                    {mutation.isPending ? 'Guardando...' : 'Guardar'}
                  </button>
                  <span className="helper">Los campos marcados son obligatorios.</span>
                </div>
            </form>

            {toast && <div className="toast">{toast}</div>}
        </>
    );
}
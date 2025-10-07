import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { updatePersona } from '../lib/api';
import { IPersona, IPersonaUpdate } from '../types/persona';
import { useEffect } from 'react';

// Esquema de validación para la actualización (sin RUT)
const schema = z.object({
    nombre: z.string().min(1, 'Nombre es obligatorio'),
    apellido: z.string().min(1, 'Apellido es obligatorio'),
    fechaNacimiento: z.string().refine((val) => new Date(val) < new Date(), 'Debe ser una fecha pasada.'),
    calle: z.string().min(1, 'Calle es obligatoria'),
    comuna: z.string().min(1, 'Comuna es obligatoria'),
    region: z.string().min(1, 'Región es obligatoria'),
});

type FormValues = z.infer<typeof schema>;

interface Props {
    persona: IPersona;
    onClose: () => void;
}

export default function PersonaEditModal({ persona, onClose }: Props) {
    const queryClient = useQueryClient();
    const { register, handleSubmit, formState: { errors, isSubmitting }, reset } = useForm<FormValues>({
        resolver: zodResolver(schema),
        // Pre-cargamos el formulario con los datos de la persona
        defaultValues: {
            nombre: persona.nombre,
            apellido: persona.apellido,
            fechaNacimiento: persona.fechaNacimiento,
            calle: persona.calle,
            comuna: persona.comuna,
            region: persona.region,
        }
    });
    
    useEffect(() => {
        reset(persona);
    }, [persona, reset]);

    const mutation = useMutation({
        mutationFn: (data: IPersonaUpdate) => updatePersona(persona.id, data),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['persons'] });
            onClose();
        },
        onError: (error: any) => {
            const errorMessage = error?.response?.data?.details || error.message;
            alert('Error al actualizar: ' + errorMessage);
        }
    });

    const onSubmit = (data: FormValues) => {
        mutation.mutate(data);
    };

    return (
        <div className="modal-backdrop">
            <div className="modal-content card">
                <div className="card-header">
                    <h3>Editando a {persona.nombre} {persona.apellido}</h3>
                    <button className="btn-icon" onClick={onClose} style={{ background: 'transparent', border: 'none' }}>
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
                    </button>
                </div>
                <div className="card-body">
                    <form onSubmit={handleSubmit(onSubmit)} className="form-grid">
                        <label>Nombre
                            <input {...register('nombre')} />
                            {errors.nombre && <span className="error">{errors.nombre.message}</span>}
                        </label>
                        <label>Apellido
                            <input {...register('apellido')} />
                            {errors.apellido && <span className="error">{errors.apellido.message}</span>}
                        </label>
                        <label>Fecha Nacimiento
                            <input type="date" {...register('fechaNacimiento')} />
                            {errors.fechaNacimiento && <span className="error">{errors.fechaNacimiento.message}</span>}
                        </label>
                        <label className="full">Calle
                            <input {...register('calle')} />
                            {errors.calle && <span className="error">{errors.calle.message}</span>}
                        </label>
                        <label>Comuna
                            <input {...register('comuna')} />
                            {errors.comuna && <span className="error">{errors.comuna.message}</span>}
                        </label>
                        <label>Región
                            <input {...register('region')} />
                            {errors.region && <span className="error">{errors.region.message}</span>}
                        </label>

                        <div className="full" style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
                            <button className="btn secondary" type="button" onClick={onClose}>Cancelar</button>
                            <button className="btn" type="submit" disabled={mutation.isPending || isSubmitting}>
                                {mutation.isPending ? 'Guardando...' : 'Guardar Cambios'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
}
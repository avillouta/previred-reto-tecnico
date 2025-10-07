import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { listPersons, deletePersona } from '../lib/api';
import { IPersona } from '../types/persona';
import PersonaEditModal from './PersonaEditModal';

export default function PersonTable() {
    const queryClient = useQueryClient();
    const [editingPerson, setEditingPerson] = useState<IPersona | null>(null);

    // Usamos el hook useQuery para manejar el fetching y el estado (isLoading, refetch)
    const { data, isLoading, isError, error, refetch } = useQuery({
        queryKey: ['persons'],
        queryFn: listPersons,
        refetchInterval: 60000,
    });

    const deleteMutation = useMutation({
        mutationFn: deletePersona,
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['persons'] });
        },
    });

    const handleDelete = (id: number) => {
        if (window.confirm('¿Estás seguro de que quieres eliminar a esta persona?')) {
            deleteMutation.mutate(id);
        }
    };

    if (isLoading) return <p>Cargando personas...</p>;
    if (isError) return <p className="error-text">Error al cargar: {error?.message}</p>;

    return (
        <>
            <div>
                <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                    <button className="btn secondary" onClick={() => refetch()} disabled={isLoading}>
                        {isLoading ? 'Cargando…' : 'Refrescar'}
                    </button>
                    {isError && <span className="error">{error?.message}</span>}
                </div>

                <div style={{ overflowX: 'auto', marginTop: 12 }}>
                    <table className="table">
                        <thead>
                            <tr>
                                <th>RUT</th>
                                <th>Nombre Completo</th>
                                <th>Edad</th>
                                <th>Dirección</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {data?.map(p => (
                                <tr key={p.id}>
                                    <td>{p.rut}</td>
                                    <td>{`${p.nombre} ${p.apellido}`}</td>
                                    <td>{p.edad ?? '-'}</td>
                                    <td>{`${p.calle}, ${p.comuna}, ${p.region}`}</td>
                                    <td>
                                        {p.status === 'OK' ? (
                                            <span className="badge badge-success">✅ OK</span>
                                        ) : (
                                            <span className="badge badge-warning">⏳ (STAGED)</span>
                                        )}
                                    </td>
                                    <td>
                                        <div style={{ display: 'flex', gap: '8px' }}>
                                            <button className="btn secondary btn-icon" onClick={() => setEditingPerson(p)} title="Editar">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                                    <path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z"></path>
                                                </svg>
                                            </button>

                                            <button
                                                className="btn btn-icon"
                                                style={{ background: 'var(--danger)' }}
                                                onClick={() => handleDelete(p.id)}
                                                disabled={deleteMutation.isPending}
                                            >
                                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                                    <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                                                </svg>
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            {(!data || data.length === 0) && !isLoading && <tr><td colSpan={5} className="helper">Sin datos</td></tr>}
                        </tbody>
                    </table>
                </div>
            </div>


            {editingPerson && (
                <PersonaEditModal
                    persona={editingPerson}
                    onClose={() => setEditingPerson(null)}
                />
            )}
        </>
    );
}
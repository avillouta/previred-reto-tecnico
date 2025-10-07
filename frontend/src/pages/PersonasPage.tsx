import PersonaForm from '../components/PersonaForm'
import PersonaTable from '../components/PersonaTable'

export default function PersonasPage(){
  return (
    <>
      <header className="app-header">
        <h1>Personas – Reto Previred</h1>
        <span className="badge">Demo</span>
      </header>

      <main className="container">
        <div className="grid">
          <section className="card">
            <div className="card-header">Nueva persona</div>
            <div className="card-body">
              <PersonaForm />
            </div>
          </section>

          <section className="card">
            <div className="card-header">Listado</div>
            <div className="card-body">
              <PersonaTable />
            </div>
          </section>
        </div>
      </main>
    </>
  )
}

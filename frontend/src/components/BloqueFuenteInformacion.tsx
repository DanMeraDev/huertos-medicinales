import { useId } from 'react'
import { Link } from 'react-router'
import './BloqueFuenteInformacion.css'

export const AVISO_MEDICO_MSP =
  'Esta información es educativa y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano.'

const FUENTE_RESPALDO = 'Fuente en revisión por el MSP'

export interface BloqueFuenteInformacionProps {
  fuenteInformacion?: string | null
  mostrarAvisoMedico?: boolean
  enlaceVerTodas?: boolean
}

export function BloqueFuenteInformacion({
  fuenteInformacion,
  mostrarAvisoMedico = true,
  enlaceVerTodas = true,
}: BloqueFuenteInformacionProps) {
  const idTitulo = useId()
  const textoFuente = fuenteInformacion?.trim() ? fuenteInformacion.trim() : FUENTE_RESPALDO

  return (
    <section className="bloque-fuente" aria-labelledby={idTitulo}>
      <h4 id={idTitulo} className="bloque-fuente-titulo">
        Fuente de información
      </h4>
      <p className="bloque-fuente-texto">{textoFuente}</p>
      {mostrarAvisoMedico && (
        <p className="bloque-fuente-aviso" role="note">
          <span className="bloque-fuente-aviso-icono" aria-hidden="true">
            !
          </span>
          <span>{AVISO_MEDICO_MSP}</span>
        </p>
      )}
      {enlaceVerTodas && (
        <div className="bloque-fuente-acciones">
          <Link to="/referencias" className="bloque-fuente-enlace">
            Ver todas las referencias
          </Link>
        </div>
      )}
    </section>
  )
}
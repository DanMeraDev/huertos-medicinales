import { useId, useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router'
import { ApiError } from '../../api/client'
import {
  cerrarSesion,
  marcarAceptacionLegalCompletada,
  obtenerSesionActiva,
} from '../../api/sesion'
import { Boton } from '../../components/Boton'
import { KintiGuia } from '../../components/KintiGuia'
import { ModalDocumentoLegal, type TipoDocumentoLegal } from '../../components/ModalDocumentoLegal'
import { Notificacion } from '../../components/Notificacion'
import { aceptarTerminosLegales, PANEL_POR_ROL } from './authApi'
import './FormularioAceptacionLegal.css'

export function FormularioAceptacionLegal() {
  const idBase = useId()
  const navegar = useNavigate()
  const [aceptaTerminos, setAceptaTerminos] = useState(false)
  const [consentimientoDatos, setConsentimientoDatos] = useState(false)
  const [aceptaReglasForo, setAceptaReglasForo] = useState(false)
  const [documentoLectura, setDocumentoLectura] = useState<TipoDocumentoLegal | null>(null)
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)

  const todasMarcadas = aceptaTerminos && consentimientoDatos && aceptaReglasForo

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!todasMarcadas) {
      return
    }
    setEnviando(true)
    setError(null)
    try {
      await aceptarTerminosLegales({
        aceptaTerminos,
        consentimientoDatos,
        aceptaReglasForo,
      })
      const sesionActual = obtenerSesionActiva()
      marcarAceptacionLegalCompletada()
      if (!sesionActual) {
        navegar('/login', { replace: true })
        return
      }
      navegar(sesionActual.requiereCambioClave ? '/cambiar-clave' : PANEL_POR_ROL[sesionActual.rol], {
        replace: true,
      })
    } catch (falla) {
      if (!(falla instanceof ApiError)) {
        throw falla
      }
      if (falla.status === 401 || falla.status === 403) {
        cerrarSesion()
        navegar('/login', { replace: true })
        return
      }
      setError(falla)
      setEnviando(false)
    }
  }

  function salir() {
    cerrarSesion()
    navegar('/login', { replace: true })
  }

  const idTerminos = `${idBase}-terminos`
  const idLopdp = `${idBase}-lopdp`
  const idReglasForo = `${idBase}-foro`

  return (
    <>
      <form className="aceptacion-legal" onSubmit={enviar} noValidate>
        <header className="aceptacion-legal-cabecera">
          <KintiGuia variante="sabiduria" tamano={96} className="aceptacion-legal-kinti" />
          <h1 className="aceptacion-legal-titulo">Aceptación legal obligatoria</h1>
          <p className="aceptacion-legal-mensaje">
            Antes de continuar, revisa y acepta nuestras reglas de convivencia
          </p>
        </header>

        {error && <Notificacion tipo="error" mensaje={error.message} />}

        <div className="aceptacion-legal-lista">
          <div className="aceptacion-legal-item">
            <div className="aceptacion-legal-fila">
              <input
                id={idTerminos}
                type="checkbox"
                checked={aceptaTerminos}
                onChange={(evento) => setAceptaTerminos(evento.target.checked)}
              />
              <label htmlFor={idTerminos} className="aceptacion-legal-etiqueta">
                Acepto los Términos y Condiciones de uso de Hampi Muyu
              </label>
              <button
                type="button"
                className="aceptacion-legal-leer"
                aria-label="Leer Términos y Condiciones"
                onClick={() => setDocumentoLectura('TERMINOS')}
              >
                Leer
              </button>
            </div>
            {error?.errores?.aceptaTerminos && <p className="campo-error">{error.errores.aceptaTerminos}</p>}
          </div>

          <div className="aceptacion-legal-item">
            <div className="aceptacion-legal-fila">
              <input
                id={idLopdp}
                type="checkbox"
                checked={consentimientoDatos}
                onChange={(evento) => setConsentimientoDatos(evento.target.checked)}
              />
              <label htmlFor={idLopdp} className="aceptacion-legal-etiqueta">
                Autorizo el tratamiento de mis datos personales conforme a la LOPDP
              </label>
              <button
                type="button"
                className="aceptacion-legal-leer"
                aria-label="Leer Protección de Datos (LOPDP)"
                onClick={() => setDocumentoLectura('LOPDP')}
              >
                Leer
              </button>
            </div>
            {error?.errores?.consentimientoDatos && (
              <p className="campo-error">{error.errores.consentimientoDatos}</p>
            )}
          </div>

          <div className="aceptacion-legal-item">
            <div className="aceptacion-legal-fila">
              <input
                id={idReglasForo}
                type="checkbox"
                checked={aceptaReglasForo}
                onChange={(evento) => setAceptaReglasForo(evento.target.checked)}
              />
              <label htmlFor={idReglasForo} className="aceptacion-legal-etiqueta">
                Acepto las Reglas de participación del Foro Comunitario
              </label>
              <button
                type="button"
                className="aceptacion-legal-leer"
                aria-label="Leer Reglas del Foro"
                onClick={() => setDocumentoLectura('REGLAS_FORO')}
              >
                Leer
              </button>
            </div>
            {error?.errores?.aceptaReglasForo && (
              <p className="campo-error">{error.errores.aceptaReglasForo}</p>
            )}
          </div>
        </div>

        <div className="aceptacion-legal-acciones">
          <Boton type="submit" disabled={!todasMarcadas || enviando}>
            {enviando ? 'Guardando…' : 'Aceptar y continuar'}
          </Boton>
          <Boton variante="secundario" onClick={salir} disabled={enviando}>
            Cerrar sesión
          </Boton>
        </div>
      </form>

      <ModalDocumentoLegal
        abierto={documentoLectura !== null}
        tipoDocumento={documentoLectura}
        alCerrar={() => setDocumentoLectura(null)}
      />
    </>
  )
}

import { useId, useState, type FormEvent } from 'react'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { KintiGuia } from '../../components/KintiGuia'
import { ModalDocumentoLegal, type TipoDocumentoLegal } from '../../components/ModalDocumentoLegal'
import { Notificacion } from '../../components/Notificacion'
import { registrarUsuarioForo, type RegistrarUsuarioForoRequest } from './foroAuthApi'
import './RegistroForoForm.css'

export interface RegistroForoFormProps {
  alRegistrar: () => void
}

const REGEX_CORREO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const REGEX_PASSWORD = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{12,}$/

const MENSAJE_CONFIRMACION_DISTINTA = 'La contraseña y su confirmación no coinciden'
const MENSAJE_MENOR_DE_EDAD =
  'El usuario debe ser mayor de 18 años para ser registrado en la plataforma'

function esFechaAnteriorAHoy(fechaIso: string): boolean {
  const [anioTexto, mesTexto, diaTexto] = fechaIso.split('-')
  const anio = Number(anioTexto)
  const mes = Number(mesTexto)
  const dia = Number(diaTexto)
  if (!anio || !mes || !dia) {
    return false
  }
  const hoy = new Date()
  const hoySinHora = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate())
  const fecha = new Date(anio, mes - 1, dia)
  return fecha.getTime() < hoySinHora.getTime()
}

function esMayorDeEdad(fechaIso: string): boolean {
  const [anioTexto, mesTexto, diaTexto] = fechaIso.split('-')
  const anio = Number(anioTexto)
  const mes = Number(mesTexto)
  const dia = Number(diaTexto)
  if (!anio || !mes || !dia) {
    return false
  }
  const hoy = new Date()
  let edad = hoy.getFullYear() - anio
  const mesActual = hoy.getMonth() + 1
  if (mesActual < mes || (mesActual === mes && hoy.getDate() < dia)) {
    edad -= 1
  }
  return edad >= 18
}

function validarDatos(datos: RegistrarUsuarioForoRequest): Record<string, string> {
  const errores: Record<string, string> = {}

  const nombre = datos.nombreCompleto.trim()
  if (!nombre) {
    errores.nombreCompleto = 'El nombre completo es obligatorio'
  } else if (nombre.length > 120) {
    errores.nombreCompleto = 'El nombre completo admite hasta 120 caracteres'
  }

  const correo = datos.correo.trim()
  if (!correo) {
    errores.correo = 'El correo es obligatorio'
  } else if (correo.length > 180) {
    errores.correo = 'El correo admite hasta 180 caracteres'
  } else if (!REGEX_CORREO.test(correo)) {
    errores.correo = 'Formato de correo inválido'
  }

  if (!datos.fechaNacimiento.trim()) {
    errores.fechaNacimiento = 'La fecha de nacimiento es obligatoria'
  } else if (!esFechaAnteriorAHoy(datos.fechaNacimiento)) {
    errores.fechaNacimiento = 'La fecha de nacimiento debe ser anterior a hoy'
  } else if (!esMayorDeEdad(datos.fechaNacimiento)) {
    errores.fechaNacimiento = MENSAJE_MENOR_DE_EDAD
  }

  if (!datos.password.trim()) {
    errores.password = 'La contraseña es obligatoria'
  } else if (!REGEX_PASSWORD.test(datos.password)) {
    errores.password =
      'La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, una minúscula y un número'
  }

  if (!datos.confirmarPassword.trim()) {
    errores.confirmarPassword = 'La confirmación de la contraseña es obligatoria'
  } else if (datos.password !== datos.confirmarPassword) {
    errores.confirmarPassword = MENSAJE_CONFIRMACION_DISTINTA
  }

  if (!datos.aceptaTerminos) {
    errores.aceptaTerminos = 'Debe aceptar los Términos y Condiciones'
  }
  if (!datos.consentimientoDatos) {
    errores.consentimientoDatos =
      'Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP'
  }
  if (!datos.aceptaReglasForo) {
    errores.aceptaReglasForo = 'Debe aceptar las Reglas de participación del Foro'
  }

  return errores
}

export function RegistroForoForm({ alRegistrar }: RegistroForoFormProps) {
  const idBase = useId()
  const [nombreCompleto, setNombreCompleto] = useState('')
  const [correo, setCorreo] = useState('')
  const [fechaNacimiento, setFechaNacimiento] = useState('')
  const [password, setPassword] = useState('')
  const [confirmarPassword, setConfirmarPassword] = useState('')
  const [aceptaTerminos, setAceptaTerminos] = useState(false)
  const [consentimientoDatos, setConsentimientoDatos] = useState(false)
  const [aceptaReglasForo, setAceptaReglasForo] = useState(false)
  const [documentoLectura, setDocumentoLectura] = useState<TipoDocumentoLegal | null>(null)
  const [erroresCampos, setErroresCampos] = useState<Record<string, string>>({})
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  function limpiarErrorCampo(campo: string) {
    setErroresCampos((actuales) => {
      if (!(campo in actuales)) {
        return actuales
      }
      const siguientes = { ...actuales }
      delete siguientes[campo]
      return siguientes
    })
  }

  async function manejarEnvio(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErrorGeneral(null)

    const datos: RegistrarUsuarioForoRequest = {
      nombreCompleto: nombreCompleto.trim(),
      correo: correo.trim(),
      fechaNacimiento,
      password,
      confirmarPassword,
      aceptaTerminos,
      consentimientoDatos,
      aceptaReglasForo,
    }

    const erroresLocales = validarDatos(datos)
    if (Object.keys(erroresLocales).length > 0) {
      setErroresCampos(erroresLocales)
      return
    }

    setErroresCampos({})
    setEnviando(true)
    try {
      await registrarUsuarioForo(datos)
      alRegistrar()
    } catch (falla) {
      if (!(falla instanceof ApiError)) {
        throw falla
      }
      if (falla.errores && Object.keys(falla.errores).length > 0) {
        setErroresCampos(falla.errores)
      } else if (falla.message === MENSAJE_CONFIRMACION_DISTINTA) {
        setErroresCampos({ confirmarPassword: falla.message })
      } else if (falla.message === MENSAJE_MENOR_DE_EDAD) {
        setErroresCampos({ fechaNacimiento: falla.message })
      } else {
        setErrorGeneral(falla.message)
      }
      setEnviando(false)
    }
  }

  const idTerminos = `${idBase}-terminos`
  const idTerminosError = `${idBase}-terminos-error`
  const idLopdp = `${idBase}-lopdp`
  const idLopdpError = `${idBase}-lopdp-error`
  const idReglas = `${idBase}-reglas`
  const idReglasError = `${idBase}-reglas-error`

  return (
    <>
      <form className="registro-foro" onSubmit={manejarEnvio} noValidate>
        <header className="registro-foro-cabecera">
          <KintiGuia variante="sabiduria" tamano={96} className="registro-foro-kinti" />
          <h1 className="registro-foro-titulo">Crear cuenta para el Foro</h1>
          <p className="registro-foro-subtitulo">
            Crea tu cuenta ciudadana gratuita para consultar y compartir experiencias en el Foro
            Comunitario
          </p>
        </header>

        {errorGeneral && <Notificacion tipo="error" mensaje={errorGeneral} />}

        <CampoTexto
          etiqueta="Nombre completo"
          type="text"
          autoComplete="name"
          required
          valor={nombreCompleto}
          alCambiar={(valor) => {
            setNombreCompleto(valor)
            limpiarErrorCampo('nombreCompleto')
          }}
          error={erroresCampos.nombreCompleto}
        />

        <CampoTexto
          etiqueta="Correo electrónico"
          type="email"
          autoComplete="email"
          required
          valor={correo}
          alCambiar={(valor) => {
            setCorreo(valor)
            limpiarErrorCampo('correo')
          }}
          error={erroresCampos.correo}
        />

        <CampoTexto
          etiqueta="Fecha de nacimiento"
          type="date"
          autoComplete="bday"
          required
          valor={fechaNacimiento}
          alCambiar={(valor) => {
            setFechaNacimiento(valor)
            limpiarErrorCampo('fechaNacimiento')
          }}
          error={erroresCampos.fechaNacimiento}
        />

        <CampoTexto
          etiqueta="Contraseña"
          type="password"
          autoComplete="new-password"
          alternarVisibilidadClave
          required
          valor={password}
          alCambiar={(valor) => {
            setPassword(valor)
            limpiarErrorCampo('password')
          }}
          error={erroresCampos.password}
        />

        <CampoTexto
          etiqueta="Confirmar contraseña"
          type="password"
          autoComplete="new-password"
          alternarVisibilidadClave
          required
          valor={confirmarPassword}
          alCambiar={(valor) => {
            setConfirmarPassword(valor)
            limpiarErrorCampo('confirmarPassword')
          }}
          error={erroresCampos.confirmarPassword}
        />

        <fieldset className="registro-foro-legal">
          <legend className="registro-foro-legal-leyenda">Aceptación legal obligatoria</legend>

          <div className="registro-foro-legal-item">
            <div className="registro-foro-legal-fila">
              <input
                id={idTerminos}
                type="checkbox"
                checked={aceptaTerminos}
                aria-invalid={Boolean(erroresCampos.aceptaTerminos)}
                aria-describedby={erroresCampos.aceptaTerminos ? idTerminosError : undefined}
                onChange={(evento) => {
                  setAceptaTerminos(evento.target.checked)
                  limpiarErrorCampo('aceptaTerminos')
                }}
              />
              <label htmlFor={idTerminos} className="registro-foro-legal-etiqueta">
                Acepto los Términos y Condiciones
              </label>
              <button
                type="button"
                className="registro-foro-legal-leer"
                aria-label="Leer Términos y Condiciones"
                onClick={() => setDocumentoLectura('TERMINOS')}
              >
                Leer
              </button>
            </div>
            {erroresCampos.aceptaTerminos && (
              <p id={idTerminosError} className="campo-error">
                {erroresCampos.aceptaTerminos}
              </p>
            )}
          </div>

          <div className="registro-foro-legal-item">
            <div className="registro-foro-legal-fila">
              <input
                id={idLopdp}
                type="checkbox"
                checked={consentimientoDatos}
                aria-invalid={Boolean(erroresCampos.consentimientoDatos)}
                aria-describedby={erroresCampos.consentimientoDatos ? idLopdpError : undefined}
                onChange={(evento) => {
                  setConsentimientoDatos(evento.target.checked)
                  limpiarErrorCampo('consentimientoDatos')
                }}
              />
              <label htmlFor={idLopdp} className="registro-foro-legal-etiqueta">
                Autorizo el tratamiento de mis datos personales (LOPDP)
              </label>
              <button
                type="button"
                className="registro-foro-legal-leer"
                aria-label="Leer Protección de Datos (LOPDP)"
                onClick={() => setDocumentoLectura('LOPDP')}
              >
                Leer
              </button>
            </div>
            {erroresCampos.consentimientoDatos && (
              <p id={idLopdpError} className="campo-error">
                {erroresCampos.consentimientoDatos}
              </p>
            )}
          </div>

          <div className="registro-foro-legal-item">
            <div className="registro-foro-legal-fila">
              <input
                id={idReglas}
                type="checkbox"
                checked={aceptaReglasForo}
                aria-invalid={Boolean(erroresCampos.aceptaReglasForo)}
                aria-describedby={erroresCampos.aceptaReglasForo ? idReglasError : undefined}
                onChange={(evento) => {
                  setAceptaReglasForo(evento.target.checked)
                  limpiarErrorCampo('aceptaReglasForo')
                }}
              />
              <label htmlFor={idReglas} className="registro-foro-legal-etiqueta">
                Acepto las Reglas de participación del Foro
              </label>
              <button
                type="button"
                className="registro-foro-legal-leer"
                aria-label="Leer Reglas de participación del Foro"
                onClick={() => setDocumentoLectura('REGLAS_FORO')}
              >
                Leer
              </button>
            </div>
            {erroresCampos.aceptaReglasForo && (
              <p id={idReglasError} className="campo-error">
                {erroresCampos.aceptaReglasForo}
              </p>
            )}
          </div>
        </fieldset>

        <Boton type="submit" className="registro-foro-boton" disabled={enviando}>
          {enviando ? 'Creando cuenta…' : 'Crear cuenta'}
        </Boton>
      </form>

      <ModalDocumentoLegal
        abierto={documentoLectura !== null}
        tipoDocumento={documentoLectura}
        alCerrar={() => setDocumentoLectura(null)}
      />
    </>
  )
}

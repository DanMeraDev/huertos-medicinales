import { useId, useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { BuscadorNombreBodega } from './BuscadorNombreBodega'
import { buscarCoincidenciasAbono, registrarIngresoAbono } from './bodegaApi'
import { formatearCantidadAbono, leerCantidadDecimal } from './formatearCantidadAbono'
import { normalizarTexto } from './normalizarTexto'
import { raizNombre } from './raizNombre'
import type {
  AbonoResponse,
  CategoriaAbono,
  IngresoAbonoResponse,
  UnidadAbono,
} from './types'
import './FormularioMovimientoAbono.css'

export interface FormularioMovimientoAbonoProps {
  modo: 'INGRESO'
}

type ModoMovimiento = FormularioMovimientoAbonoProps['modo']

const OPCIONES_CATEGORIA: OpcionSelector[] = [
  { valor: 'ABONO_ORGANICO', etiqueta: 'Abono orgánico' },
  { valor: 'COMPOST', etiqueta: 'Compost' },
]

const OPCIONES_UNIDAD: OpcionSelector[] = [
  { valor: 'KILOGRAMOS', etiqueta: 'kg' },
  { valor: 'LITROS', etiqueta: 'L' },
]

const ETIQUETA_CANTIDAD: Record<ModoMovimiento, string> = {
  INGRESO: 'Cantidad de ingreso',
}

const TEXTO_BOTON: Record<ModoMovimiento, string> = {
  INGRESO: 'Registrar ingreso',
}

interface BusquedaRealizada {
  categoria: CategoriaAbono
  texto: string
  resultado: AbonoResponse[]
}

interface Aviso {
  tipo: 'exito' | 'error'
  mensaje: string
}

function mismoNombre(nombre: string, otro: string) {
  return normalizarTexto(nombre) === normalizarTexto(otro)
}

function mensajeDeExito({ abono, nueva }: IngresoAbonoResponse) {
  const cantidadTexto = formatearCantidadAbono(abono.cantidad, abono.unidad)
  return nueva
    ? `${abono.nombre} registrado en bodega: ${cantidadTexto}`
    : `Ingreso registrado: ${abono.nombre}, ${cantidadTexto} en bodega`
}

export function FormularioMovimientoAbono({ modo }: FormularioMovimientoAbonoProps) {
  const idDescripcion = useId()
  const idErrorDescripcion = `${idDescripcion}-error`

  const [categoria, setCategoria] = useState<CategoriaAbono | ''>('')
  const [nombre, setNombre] = useState('')
  const [elegido, setElegido] = useState<AbonoResponse | null>(null)
  const [busqueda, setBusqueda] = useState<BusquedaRealizada | null>(null)
  const [unidad, setUnidad] = useState<UnidadAbono>('KILOGRAMOS')
  const [descripcion, setDescripcion] = useState('')
  const [cantidadIngreso, setCantidadIngreso] = useState('')
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [aviso, setAviso] = useState<Aviso | null>(null)
  const [parecido, setParecido] = useState<AbonoResponse | null>(null)
  const [enviando, setEnviando] = useState(false)

  const coincidencias =
    busqueda && busqueda.categoria === categoria && busqueda.texto === nombre ? busqueda.resultado : []
  const existente = elegido ?? coincidencias.find((opcion) => mismoNombre(opcion.nombre, nombre)) ?? null
  const hayNombre = nombre.trim() !== ''
  const esExistente = Boolean(existente)
  const unidadEfectiva: UnidadAbono = existente ? existente.unidad : unidad
  const descripcionEfectiva = existente ? (existente.descripcion ?? '') : descripcion
  const cantidadActual = existente?.cantidad ?? 0
  const ingreso = leerCantidadDecimal(cantidadIngreso)
  const ingresoValido = ingreso !== null && ingreso > 0

  function mostrarError(error: unknown) {
    if (error instanceof ApiError && error.errores) {
      setErrores(error.errores)
      return
    }
    setAviso({
      tipo: 'error',
      mensaje: error instanceof ApiError ? error.message : 'Error de conexión con el servidor',
    })
  }

  async function buscarCoincidencias(texto: string): Promise<AbonoResponse[]> {
    if (!categoria) {
      return []
    }
    try {
      const resultado = await buscarCoincidenciasAbono(categoria, texto)
      setBusqueda({ categoria, texto, resultado })
      return resultado
    } catch (error) {
      mostrarError(error)
      return []
    }
  }

  function cambiarCategoria(valor: string) {
    setCategoria(valor as CategoriaAbono)
    setNombre('')
    setElegido(null)
    setUnidad('KILOGRAMOS')
    setDescripcion('')
    setCantidadIngreso('')
    setErrores((previos) => ({ ...previos, categoria: '' }))
  }

  function cambiarNombre(texto: string) {
    setNombre(texto)
    setElegido(null)
    setErrores((previos) => ({ ...previos, nombre: '' }))
  }

  function elegirAbono(abono: AbonoResponse) {
    setNombre(abono.nombre)
    setElegido(abono)
    setUnidad(abono.unidad)
    setDescripcion(abono.descripcion ?? '')
  }

  function limpiarFormulario() {
    setCategoria('')
    setNombre('')
    setElegido(null)
    setUnidad('KILOGRAMOS')
    setDescripcion('')
    setCantidadIngreso('')
    setErrores({})
  }

  async function buscarParecido(): Promise<AbonoResponse | null> {
    if (existente || !categoria || !hayNombre) {
      return null
    }
    const porRaiz = await buscarCoincidenciasAbono(categoria, raizNombre(nombre))
    return [...porRaiz, ...coincidencias].find((opcion) => !mismoNombre(opcion.nombre, nombre)) ?? null
  }

  async function registrar() {
    const respuesta = await registrarIngresoAbono({
      categoria: categoria || null,
      nombre,
      unidad: unidadEfectiva,
      descripcion: descripcionEfectiva,
      cantidadIngreso: ingreso,
    })
    setAviso({ tipo: 'exito', mensaje: mensajeDeExito(respuesta) })
    limpiarFormulario()
  }

  async function conEnvio(accion: () => Promise<void>) {
    setAviso(null)
    setErrores({})
    setEnviando(true)
    try {
      await accion()
    } catch (error) {
      mostrarError(error)
    } finally {
      setEnviando(false)
    }
  }

  function alEnviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    void conEnvio(async () => {
      const similar = await buscarParecido()
      if (similar) {
        setParecido(similar)
      } else {
        await registrar()
      }
    })
  }

  function usarParecido(abono: AbonoResponse) {
    elegirAbono(abono)
    setParecido(null)
  }

  function confirmarDistinto() {
    setParecido(null)
    void conEnvio(registrar)
  }

  return (
    <form className="formulario-abono" onSubmit={alEnviar} noValidate>
      {aviso && (
        <div className="formulario-abono-aviso">
          <Notificacion tipo={aviso.tipo} mensaje={aviso.mensaje} />
          {aviso.tipo === 'exito' && (
            <Link to="/bodega/inventario?pestana=abonos" className="formulario-abono-enlace">
              Ver inventario
            </Link>
          )}
        </div>
      )}

      <Selector
        etiqueta="Categoría"
        opciones={OPCIONES_CATEGORIA}
        valor={categoria}
        alCambiar={cambiarCategoria}
        error={errores.categoria}
      />

      <div className="formulario-abono-nombre">
        <BuscadorNombreBodega
          etiqueta="Nombre"
          valor={nombre}
          onCambiarTexto={cambiarNombre}
          buscar={buscarCoincidencias}
          onElegir={elegirAbono}
        />
        {errores.nombre && <p className="campo-error">{errores.nombre}</p>}
      </div>

      <div className="formulario-abono-unidad">
        <Selector
          etiqueta="Unidad"
          opciones={OPCIONES_UNIDAD}
          valor={unidadEfectiva}
          alCambiar={(valor) => {
            setUnidad(valor as UnidadAbono)
            setErrores((previos) => ({ ...previos, unidad: '' }))
          }}
          disabled={!hayNombre || esExistente}
          error={errores.unidad}
        />
        {hayNombre && !esExistente && (
          <p className="formulario-abono-ayuda">
            La unidad se define al crear el registro y no cambia después (kg para sólidos, L para líquidos)
          </p>
        )}
      </div>

      <div className="campo">
        <label htmlFor={idDescripcion} className="campo-etiqueta">
          Descripción
        </label>
        <textarea
          id={idDescripcion}
          className="campo-control formulario-abono-descripcion"
          rows={3}
          maxLength={300}
          value={descripcionEfectiva}
          onChange={(evento) => {
            setDescripcion(evento.target.value)
            setErrores((previos) => ({ ...previos, descripcion: '' }))
          }}
          readOnly={esExistente}
          disabled={!hayNombre}
          aria-invalid={Boolean(errores.descripcion)}
          aria-describedby={errores.descripcion ? idErrorDescripcion : undefined}
        />
        {errores.descripcion && (
          <p id={idErrorDescripcion} className="campo-error">
            {errores.descripcion}
          </p>
        )}
      </div>

      <div className="formulario-abono-cantidades">
        <div className="formulario-abono-actual">
          <CampoTexto
            etiqueta="Cantidad actual"
            valor={hayNombre ? formatearCantidadAbono(cantidadActual, unidadEfectiva) : ''}
            alCambiar={() => undefined}
            readOnly
            disabled={!hayNombre}
          />
          {hayNombre && !esExistente && <span className="formulario-abono-nuevo">Nuevo abono</span>}
        </div>

        <CampoTexto
          etiqueta={ETIQUETA_CANTIDAD[modo]}
          type="text"
          inputMode="decimal"
          valor={cantidadIngreso}
          alCambiar={(valor) => {
            setCantidadIngreso(valor)
            setErrores((previos) => ({ ...previos, cantidadIngreso: '' }))
          }}
          disabled={!hayNombre}
          error={errores.cantidadIngreso}
        />
      </div>

      {hayNombre && ingresoValido && (
        <p className="formulario-abono-total">
          {`Quedarán ${formatearCantidadAbono(cantidadActual + ingreso, unidadEfectiva)} en bodega`}
        </p>
      )}

      <div className="formulario-abono-acciones">
        <Boton type="submit" disabled={enviando}>
          {TEXTO_BOTON[modo]}
        </Boton>
      </div>

      {parecido && (
        <Modal
          abierto
          titulo={`Ya tienes registrado algo parecido: ${parecido.nombre}`}
          textoCancelar={`Usar ${parecido.nombre}`}
          alCancelar={() => usarParecido(parecido)}
          acciones={<Boton onClick={confirmarDistinto}>Sí, es distinto</Boton>}
        >
          <p>¿Es un abono distinto?</p>
        </Modal>
      )}
    </form>
  )
}

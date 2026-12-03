import { useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { BuscadorNombreBodega } from './BuscadorNombreBodega'
import { buscarCoincidenciasHerramienta, registrarIngresoHerramienta } from './bodegaApi'
import { normalizarTexto } from './normalizarTexto'
import { raizNombre } from './raizNombre'
import type { CategoriaHerramienta, HerramientaResponse, IngresoHerramientaResponse } from './types'
import './FormularioMovimientoHerramienta.css'

export interface FormularioMovimientoHerramientaProps {
  modo: 'INGRESO'
}

type ModoMovimiento = FormularioMovimientoHerramientaProps['modo']

const OPCIONES_CATEGORIA: OpcionSelector[] = [
  { valor: 'HERRAMIENTA', etiqueta: 'Herramienta' },
  { valor: 'IMPLEMENTO', etiqueta: 'Implemento' },
]

const ETIQUETA_CANTIDAD: Record<ModoMovimiento, string> = { INGRESO: 'Cantidad de ingreso' }
const TEXTO_BOTON: Record<ModoMovimiento, string> = { INGRESO: 'Registrar ingreso' }

interface BusquedaRealizada {
  categoria: CategoriaHerramienta
  texto: string
  resultado: HerramientaResponse[]
}

interface Aviso {
  tipo: 'exito' | 'error'
  mensaje: string
}

function mismoNombre(nombre: string, otro: string) {
  return normalizarTexto(nombre) === normalizarTexto(otro)
}

function mensajeDeExito({ herramienta, nueva }: IngresoHerramientaResponse) {
  return nueva
    ? `${herramienta.nombre} registrado en bodega: ${herramienta.cantidad}`
    : `Ingreso registrado: ${herramienta.nombre}, ${herramienta.cantidad} en bodega`
}

export function FormularioMovimientoHerramienta({ modo }: FormularioMovimientoHerramientaProps) {
  const [categoria, setCategoria] = useState<CategoriaHerramienta | ''>('')
  const [nombre, setNombre] = useState('')
  const [elegida, setElegida] = useState<HerramientaResponse | null>(null)
  const [busqueda, setBusqueda] = useState<BusquedaRealizada | null>(null)
  const [cantidadIngreso, setCantidadIngreso] = useState('')
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [aviso, setAviso] = useState<Aviso | null>(null)
  const [parecida, setParecida] = useState<HerramientaResponse | null>(null)
  const [enviando, setEnviando] = useState(false)

  const coincidencias =
    busqueda && busqueda.categoria === categoria && busqueda.texto === nombre ? busqueda.resultado : []
  const existente = elegida ?? coincidencias.find((opcion) => mismoNombre(opcion.nombre, nombre)) ?? null
  const hayNombre = nombre.trim() !== ''
  const cantidadActual = existente?.cantidad ?? 0
  const ingreso = Number(cantidadIngreso)
  const ingresoValido = cantidadIngreso !== '' && Number.isInteger(ingreso) && ingreso > 0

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

  async function buscarCoincidencias(texto: string): Promise<HerramientaResponse[]> {
    if (!categoria) {
      return []
    }
    try {
      const resultado = await buscarCoincidenciasHerramienta(categoria, texto)
      setBusqueda({ categoria, texto, resultado })
      return resultado
    } catch (error) {
      mostrarError(error)
      return []
    }
  }

  function cambiarCategoria(valor: string) {
    setCategoria(valor as CategoriaHerramienta)
    setNombre('')
    setElegida(null)
    setCantidadIngreso('')
    setErrores((previos) => ({ ...previos, categoria: '' }))
  }

  function cambiarNombre(texto: string) {
    setNombre(texto)
    setElegida(null)
    setErrores((previos) => ({ ...previos, nombre: '' }))
  }

  function elegirHerramienta(herramienta: HerramientaResponse) {
    setNombre(herramienta.nombre)
    setElegida(herramienta)
  }

  function limpiarFormulario() {
    setCategoria('')
    setNombre('')
    setElegida(null)
    setCantidadIngreso('')
    setErrores({})
  }

  async function buscarParecida(): Promise<HerramientaResponse | null> {
    if (existente || !categoria || !hayNombre) {
      return null
    }
    const porRaiz = await buscarCoincidenciasHerramienta(categoria, raizNombre(nombre))
    return [...porRaiz, ...coincidencias].find((opcion) => !mismoNombre(opcion.nombre, nombre)) ?? null
  }

  async function registrar() {
    const respuesta = await registrarIngresoHerramienta({
      categoria: categoria || null,
      nombre,
      cantidadIngreso: cantidadIngreso === '' ? null : ingreso,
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
      const similar = await buscarParecida()
      if (similar) {
        setParecida(similar)
      } else {
        await registrar()
      }
    })
  }

  function usarParecida(herramienta: HerramientaResponse) {
    elegirHerramienta(herramienta)
    setParecida(null)
  }

  function confirmarDistinta() {
    setParecida(null)
    void conEnvio(registrar)
  }

  return (
    <form className="formulario-herramienta" onSubmit={alEnviar} noValidate>
      {aviso && (
        <div className="formulario-herramienta-aviso">
          <Notificacion tipo={aviso.tipo} mensaje={aviso.mensaje} />
          {aviso.tipo === 'exito' && (
            <Link to="/bodega/inventario?pestana=herramientas" className="formulario-herramienta-enlace">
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

      <div className="formulario-herramienta-nombre">
        <BuscadorNombreBodega
          etiqueta="Nombre"
          valor={nombre}
          onCambiarTexto={cambiarNombre}
          buscar={buscarCoincidencias}
          onElegir={elegirHerramienta}
        />
        {errores.nombre && <p className="campo-error">{errores.nombre}</p>}
      </div>

      <div className="formulario-herramienta-cantidades">
        <div className="formulario-herramienta-actual">
          <CampoTexto
            etiqueta="Cantidad actual"
            valor={hayNombre ? String(cantidadActual) : ''}
            alCambiar={() => undefined}
            readOnly
            disabled={!hayNombre}
          />
          {hayNombre && !existente && <span className="formulario-herramienta-nueva">Nueva herramienta</span>}
        </div>

        <CampoTexto
          etiqueta={ETIQUETA_CANTIDAD[modo]}
          type="number"
          min="1"
          max="9999"
          step="1"
          inputMode="numeric"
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
        <p className="formulario-herramienta-total">{`Quedarán ${cantidadActual + ingreso} en bodega`}</p>
      )}

      <div className="formulario-herramienta-acciones">
        <Boton type="submit" disabled={enviando}>
          {TEXTO_BOTON[modo]}
        </Boton>
      </div>

      {parecida && (
        <Modal
          abierto
          titulo={`Ya tienes registrado algo parecido: ${parecida.nombre}`}
          textoCancelar={`Usar ${parecida.nombre}`}
          alCancelar={() => usarParecida(parecida)}
          acciones={<Boton onClick={confirmarDistinta}>Sí, es distinta</Boton>}
        >
          <p>¿Es una herramienta distinta?</p>
        </Modal>
      )}
    </form>
  )
}

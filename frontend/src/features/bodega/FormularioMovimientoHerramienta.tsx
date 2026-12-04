import { useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { BuscadorNombreBodega } from './BuscadorNombreBodega'
import {
  buscarCoincidenciasHerramienta,
  reducirCantidadHerramienta,
  registrarIngresoHerramienta,
} from './bodegaApi'
import { normalizarTexto } from './normalizarTexto'
import { raizNombre } from './raizNombre'
import type { CategoriaHerramienta, HerramientaResponse, IngresoHerramientaResponse } from './types'
import './FormularioMovimientoHerramienta.css'

export interface FormularioMovimientoHerramientaProps {
  modo: 'INGRESO' | 'REDUCCION'
}

type ModoMovimiento = FormularioMovimientoHerramientaProps['modo']

const OPCIONES_CATEGORIA: OpcionSelector[] = [
  { valor: 'HERRAMIENTA', etiqueta: 'Herramienta' },
  { valor: 'IMPLEMENTO', etiqueta: 'Implemento' },
]

const ETIQUETA_CANTIDAD: Record<ModoMovimiento, string> = {
  INGRESO: 'Cantidad de ingreso',
  REDUCCION: 'Cantidad a reducir',
}
const TEXTO_BOTON: Record<ModoMovimiento, string> = {
  INGRESO: 'Registrar ingreso',
  REDUCCION: 'Reducir cantidad',
}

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
  const [confirmandoReduccion, setConfirmandoReduccion] = useState(false)
  const [enviando, setEnviando] = useState(false)

  const esReduccion = modo === 'REDUCCION'
  const coincidencias =
    busqueda && busqueda.categoria === categoria && busqueda.texto === nombre ? busqueda.resultado : []
  const existente = elegida ?? coincidencias.find((opcion) => mismoNombre(opcion.nombre, nombre)) ?? null
  const hayNombre = nombre.trim() !== ''
  const camposHabilitados = esReduccion ? Boolean(elegida) : hayNombre
  const cantidadActual = (esReduccion ? elegida : existente)?.cantidad ?? 0
  const ingreso = Number(cantidadIngreso)
  const ingresoValido = cantidadIngreso !== '' && Number.isInteger(ingreso) && ingreso > 0
  const sinStockParaReducir = esReduccion && Boolean(elegida) && cantidadActual === 0
  const cantidadHabilitada = camposHabilitados && !sinStockParaReducir
  const vistaPrevia = esReduccion
    ? elegida && ingresoValido && ingreso <= cantidadActual
      ? cantidadActual - ingreso
      : null
    : hayNombre && ingresoValido
      ? cantidadActual + ingreso
      : null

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
    if (esReduccion) {
      const erroresReduccion: Record<string, string> = {}
      if (!categoria) erroresReduccion.categoria = 'La categoría es obligatoria'
      if (!elegida) erroresReduccion.nombre = 'Elige una herramienta o implemento de la lista'
      if (elegida && cantidadActual > 0) {
        if (cantidadIngreso === '') {
          erroresReduccion.cantidadReducir = 'La cantidad a reducir es obligatoria'
        } else if (!Number.isInteger(ingreso) || ingreso < 1) {
          erroresReduccion.cantidadReducir = 'La cantidad a reducir debe ser al menos 1'
        }
      }
      if (Object.keys(erroresReduccion).length > 0 || sinStockParaReducir) {
        setErrores(erroresReduccion)
        return
      }
      setErrores({})
      setAviso(null)
      setConfirmandoReduccion(true)
      return
    }
    void conEnvio(async () => {
      const similar = await buscarParecida()
      if (similar) {
        setParecida(similar)
      } else {
        await registrar()
      }
    })
  }

  async function actualizarCantidadReal(herramienta: HerramientaResponse) {
    try {
      const lista = await buscarCoincidenciasHerramienta(herramienta.categoria, herramienta.nombre)
      const actualizada = lista.find((item) => item.id === herramienta.id)
      if (actualizada) {
        setElegida(actualizada)
      }
    } catch {
      return
    }
  }

  function confirmarReduccion() {
    if (!elegida) return
    const herramienta = elegida
    setConfirmandoReduccion(false)
    void conEnvio(async () => {
      try {
        const respuesta = await reducirCantidadHerramienta(herramienta.id, { cantidadReducir: ingreso })
        setAviso({ tipo: 'exito', mensaje: `Cantidad reducida: ${respuesta.nombre}, ${respuesta.cantidad} en bodega` })
        limpiarFormulario()
      } catch (error) {
        if (error instanceof ApiError && error.status === 400 && !error.errores) {
          setErrores({ cantidadReducir: error.message })
          await actualizarCantidadReal(herramienta)
          return
        }
        throw error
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
            valor={camposHabilitados ? String(cantidadActual) : ''}
            alCambiar={() => undefined}
            readOnly
            disabled={!camposHabilitados}
          />
          {!esReduccion && hayNombre && !existente && (
            <span className="formulario-herramienta-nueva">Nueva herramienta</span>
          )}
        </div>

        <CampoTexto
          etiqueta={ETIQUETA_CANTIDAD[modo]}
          type="number"
          min="1"
          max={esReduccion ? String(cantidadActual) : '9999'}
          step="1"
          inputMode="numeric"
          valor={cantidadIngreso}
          alCambiar={(valor) => {
            setCantidadIngreso(valor)
            setErrores((previos) => ({ ...previos, cantidadIngreso: '', cantidadReducir: '' }))
          }}
          disabled={!cantidadHabilitada}
          error={
            sinStockParaReducir
              ? 'No hay unidades en bodega para reducir'
              : (errores.cantidadReducir ?? errores.cantidadIngreso)
          }
        />
      </div>

      {vistaPrevia !== null && (
        <p className="formulario-herramienta-total">{`Quedarán ${vistaPrevia} en bodega`}</p>
      )}

      <div className="formulario-herramienta-acciones">
        <Boton type="submit" disabled={enviando || sinStockParaReducir}>
          {TEXTO_BOTON[modo]}
        </Boton>
      </div>

      {confirmandoReduccion && elegida && (
        <Modal
          abierto
          titulo={`¿Reducir ${ingreso} de ${elegida.nombre}? Quedarán ${cantidadActual - ingreso} en bodega.`}
          textoCancelar="Cancelar"
          alCancelar={() => setConfirmandoReduccion(false)}
          acciones={
            <Boton onClick={confirmarReduccion} disabled={enviando}>
              Confirmar
            </Boton>
          }
        >
          <p>Esta acción actualizará el inventario disponible en bodega.</p>
        </Modal>
      )}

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

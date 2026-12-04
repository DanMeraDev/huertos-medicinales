import { useEffect, useId, useRef, useState, type KeyboardEvent } from 'react'
import '../../components/CampoTexto.css'
import './BuscadorNombreBodega.css'

const LETRAS_MINIMAS = 2
const ESPERA_ENTRE_TECLAS_MS = 300
const MAXIMO_OPCIONES = 10

export interface Opcion {
  id: number
  nombre: string
}

export interface BuscadorNombreBodegaProps<T extends Opcion> {
  etiqueta: string
  valor: string
  onCambiarTexto: (texto: string) => void
  buscar: (texto: string) => Promise<T[]>
  onElegir: (opcion: T) => void
  deshabilitado?: boolean
}

export function BuscadorNombreBodega<T extends Opcion>({
  etiqueta,
  valor,
  onCambiarTexto,
  buscar,
  onElegir,
  deshabilitado = false,
}: BuscadorNombreBodegaProps<T>) {
  const id = useId()
  const idLista = `${id}-lista`
  const [opciones, setOpciones] = useState<T[]>([])
  const [abierta, setAbierta] = useState(false)
  const [indiceActivo, setIndiceActivo] = useState(-1)
  const temporizador = useRef<ReturnType<typeof setTimeout>>(undefined)
  const ultimaBusqueda = useRef(0)

  useEffect(() => () => clearTimeout(temporizador.current), [])

  const listaVisible = abierta && valor.trim().length >= LETRAS_MINIMAS

  function cerrar() {
    setAbierta(false)
    setIndiceActivo(-1)
  }

  function cancelarBusqueda() {
    clearTimeout(temporizador.current)
    ultimaBusqueda.current += 1
  }

  function alEscribir(texto: string) {
    onCambiarTexto(texto)
    cancelarBusqueda()
    cerrar()
    if (texto.trim().length < LETRAS_MINIMAS) {
      return
    }
    const numeroBusqueda = ultimaBusqueda.current
    temporizador.current = setTimeout(async () => {
      const resultado = await buscar(texto)
      if (numeroBusqueda === ultimaBusqueda.current) {
        setOpciones(resultado.slice(0, MAXIMO_OPCIONES))
        setAbierta(true)
      }
    }, ESPERA_ENTRE_TECLAS_MS)
  }

  function elegir(opcion: T) {
    cancelarBusqueda()
    cerrar()
    onElegir(opcion)
  }

  function alPresionarTecla(evento: KeyboardEvent<HTMLInputElement>) {
    if (!listaVisible) {
      return
    }
    if (evento.key === 'Escape') {
      evento.preventDefault()
      cerrar()
    } else if (evento.key === 'Enter' && indiceActivo >= 0) {
      evento.preventDefault()
      elegir(opciones[indiceActivo])
    } else if (evento.key === 'ArrowDown' && opciones.length > 0) {
      evento.preventDefault()
      setIndiceActivo((indice) => (indice + 1) % opciones.length)
    } else if (evento.key === 'ArrowUp' && opciones.length > 0) {
      evento.preventDefault()
      setIndiceActivo((indice) => (indice <= 0 ? opciones.length - 1 : indice - 1))
    }
  }

  const idOpcion = (indice: number) => `${id}-opcion-${indice}`

  return (
    <div className="campo buscador-bodega">
      <label htmlFor={id} className="campo-etiqueta">
        {etiqueta}
      </label>
      <input
        id={id}
        type="text"
        role="combobox"
        className="campo-control"
        autoComplete="off"
        aria-autocomplete="list"
        aria-expanded={listaVisible}
        aria-controls={idLista}
        aria-activedescendant={listaVisible && indiceActivo >= 0 ? idOpcion(indiceActivo) : undefined}
        value={valor}
        disabled={deshabilitado}
        onChange={(evento) => alEscribir(evento.target.value)}
        onKeyDown={alPresionarTecla}
        onBlur={cerrar}
      />
      {listaVisible && opciones.length > 0 && (
        <ul id={idLista} role="listbox" aria-label={etiqueta} className="buscador-bodega-lista">
          {opciones.map((opcion, indice) => (
            <li
              key={opcion.id}
              id={idOpcion(indice)}
              role="option"
              aria-selected={indice === indiceActivo}
              className="buscador-bodega-opcion"
              onMouseDown={(evento) => evento.preventDefault()}
              onClick={() => elegir(opcion)}
            >
              {opcion.nombre}
            </li>
          ))}
        </ul>
      )}
      {listaVisible && opciones.length === 0 && (
        <p className="buscador-bodega-vacio">Sin coincidencias en esta categoría</p>
      )}
    </div>
  )
}

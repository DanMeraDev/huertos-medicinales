import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ModalConsentimientoLopdp } from './ModalConsentimientoLopdp'

describe('ModalConsentimientoLopdp', () => {
  it('muestra las 3 casillas desmarcadas y mantiene Confirmar y enviar deshabilitado hasta marcar las 3', async () => {
    const alAceptar = vi.fn()
    const usuario = userEvent.setup()

    render(<ModalConsentimientoLopdp abierto alCancelar={vi.fn()} alAceptar={alAceptar} />)

    const botonEnviar = screen.getByRole('button', { name: 'Confirmar y enviar' })
    const casillaTerminos = screen.getByLabelText(/Acepto los Términos y Condiciones de uso de Hampi Muyu/i)
    const casillaLopdp = screen.getByLabelText(/Autorizo el tratamiento de mis datos personales conforme a la LOPDP/i)
    const casillaForo = screen.getByLabelText(/Acepto las Reglas de participación del Foro Comunitario/i)

    expect(casillaTerminos).not.toBeChecked()
    expect(casillaLopdp).not.toBeChecked()
    expect(casillaForo).not.toBeChecked()
    expect(botonEnviar).toBeDisabled()

    await usuario.click(casillaTerminos)
    expect(botonEnviar).toBeDisabled()

    await usuario.click(casillaLopdp)
    expect(botonEnviar).toBeDisabled()

    await usuario.click(casillaForo)
    expect(botonEnviar).toBeEnabled()

    await usuario.click(botonEnviar)
    expect(alAceptar).toHaveBeenCalledOnce()
  })

  it('abre el documento legal correspondiente al pulsar Leer en cada casilla', async () => {
    const usuario = userEvent.setup()

    render(<ModalConsentimientoLopdp abierto alCancelar={vi.fn()} alAceptar={vi.fn()} />)

    const botonesLeer = screen.getAllByRole('button', { name: /^Leer/i })
    expect(botonesLeer).toHaveLength(3)

    await usuario.click(botonesLeer[0])
    expect(screen.getByRole('dialog', { name: 'Términos y Condiciones de uso' })).toBeInTheDocument()
    await usuario.click(within(screen.getByRole('dialog', { name: 'Términos y Condiciones de uso' })).getByRole('button', { name: 'Cerrar' }))

    await usuario.click(botonesLeer[2])
    expect(
      screen.getByRole('dialog', { name: 'Reglas de participación del Foro Comunitario' }),
    ).toBeInTheDocument()
  })

  it('muestra los errores por campo devueltos por el backend junto a las casillas', () => {
    render(
      <ModalConsentimientoLopdp
        abierto
        alCancelar={vi.fn()}
        alAceptar={vi.fn()}
        errores={{
          aceptaTerminos: 'Debe aceptar los Términos y Condiciones',
          consentimientoDatos: 'Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP',
          aceptaReglasForo: 'Debe aceptar las Reglas de participación del Foro',
        }}
      />,
    )

    expect(screen.getByText('Debe aceptar los Términos y Condiciones')).toBeInTheDocument()
    expect(
      screen.getByText('Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP'),
    ).toBeInTheDocument()
    expect(screen.getByText('Debe aceptar las Reglas de participación del Foro')).toBeInTheDocument()
  })
})

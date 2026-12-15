import { Navigate, Route, Routes, useLocation } from 'react-router'
import { useSesion } from './api/sesion'
import { Layout } from './components/Layout'
import { AceptacionLegalPage } from './pages/AceptacionLegalPage'
import { CambiarClavePage } from './pages/CambiarClavePage'
import { CrearUsuarioPage } from './pages/CrearUsuarioPage'
import { CalendarioLunarPage } from './pages/CalendarioLunarPage'
import { AdminCrearPlantaPage } from './pages/AdminCrearPlantaPage'
import { AdminEditarPlantaPage } from './pages/AdminEditarPlantaPage'
import { CatalogoPlantasPage } from './pages/CatalogoPlantasPage'
import { ConfiguracionHuertoPage } from './pages/ConfiguracionHuertoPage'
import { DetallePlantaPage } from './pages/DetallePlantaPage'
import { IngresoMaterialPage } from './pages/IngresoMaterialPage'
import { IngresoAbonoPage } from './pages/IngresoAbonoPage'
import { ReducirAbonoPage } from './pages/ReducirAbonoPage'
import { IngresoHerramientaPage } from './pages/IngresoHerramientaPage'
import { ReducirHerramientaPage } from './pages/ReducirHerramientaPage'
import { InicioPage } from './pages/InicioPage'
import { InventarioBodegaPage } from './pages/InventarioBodegaPage'
import { DirectorioComunidadesPage } from './pages/DirectorioComunidadesPage'
import { LoginPage } from './pages/LoginPage'
import { MiComunidadPage } from './pages/MiComunidadPage'
import { NoEncontradaPage } from './pages/NoEncontradaPage'
import { SolicitarComunidadPage } from './pages/SolicitarComunidadPage'
import { RankingComunidadesPage } from './pages/RankingComunidadesPage'
import { RankingVoluntariosPage } from './pages/RankingVoluntariosPage'
import { RegistrarMiembroPage } from './pages/RegistrarMiembroPage'
import { MiembrosComunidadPage } from './pages/MiembrosComunidadPage'
import { SolicitudesPage } from './pages/SolicitudesPage'
import { SaberesAncestralesPage } from './pages/SaberesAncestralesPage'
import { SubhuertosPage } from './pages/SubhuertosPage'
import { CatalogoActividadesPage } from './pages/CatalogoActividadesPage'
import { TalentosComunidadPage } from './pages/TalentosComunidadPage'
import { RegistroSiembraPage } from './pages/RegistroSiembraPage'
import { SiembrasHuertoPage } from './pages/SiembrasHuertoPage'
import { NuevaActividadAncestralPage } from './pages/NuevaActividadAncestralPage'
import { BandejaObservadasPage } from './pages/BandejaObservadasPage'
import { RegistroLaborMiembroPage } from './pages/RegistroLaborMiembroPage'
import { RevisionActividadesPage } from './pages/RevisionActividadesPage'
import { SubsanarEvidenciaPage } from './pages/SubsanarEvidenciaPage'
import { ConsultaMiembroPage } from './pages/ConsultaMiembroPage'
import { ReferenciasPage } from './pages/ReferenciasPage'
import { ForoPage } from './pages/ForoPage'
import { PanelModeracionForoPage } from './pages/PanelModeracionForoPage'
import { DetalleHiloForoPage } from './pages/DetalleHiloForoPage'
import { RegistroForoPage } from './pages/RegistroForoPage'

const RUTAS_PUBLICAS = [
  '/',
  '/comunidades',
  '/catalogo-plantas',
  '/saberes-ancestrales',
  '/calendario-lunar',
  '/ranking/comunidades',
  '/ranking/voluntarios',
  '/consulta-miembro',
  '/solicitar-comunidad',
  '/referencias',
  '/foro',
  '/foro/registro',
  '/login',
  '/aceptacion-legal',
]

function esRutaPublicaOExenta(pathname: string): boolean {
  return RUTAS_PUBLICAS.some((ruta) =>
    ruta === '/' ? pathname === '/' : pathname === ruta || pathname.startsWith(`${ruta}/`),
  )
}

export default function App() {
  const sesion = useSesion()
  const ubicacion = useLocation()

  if (sesion?.requiereAceptacionLegal && !esRutaPublicaOExenta(ubicacion.pathname)) {
    return <Navigate to="/aceptacion-legal" replace />
  }

  return (
    <Layout>
      <Routes>
        <Route path="/" element={<InicioPage />} />
        <Route path="/comunidades" element={<DirectorioComunidadesPage />} />
        <Route path="/catalogo-plantas" element={<CatalogoPlantasPage />} />
        <Route path="/catalogo-plantas/:id" element={<DetallePlantaPage />} />
        <Route path="/admin/plantas/nueva" element={<AdminCrearPlantaPage />} />
        <Route path="/admin/plantas/:id/editar" element={<AdminEditarPlantaPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/aceptacion-legal" element={<AceptacionLegalPage />} />
        <Route path="/cambiar-clave" element={<CambiarClavePage />} />
        <Route path="/mi-comunidad" element={<MiComunidadPage />} />
        <Route path="/huerto/configuracion" element={<ConfiguracionHuertoPage />} />
        <Route
          path="/huerto/galeria"
          element={<Navigate to="/huerto/configuracion?seccion=multimedia" replace />}
        />
        <Route path="/usuarios/nuevo" element={<CrearUsuarioPage />} />
        <Route path="/solicitar-comunidad" element={<SolicitarComunidadPage />} />
        <Route path="/ranking/comunidades" element={<RankingComunidadesPage />} />
        <Route path="/ranking/voluntarios" element={<RankingVoluntariosPage />} />
        <Route path="/comunidad/miembros" element={<MiembrosComunidadPage />} />
        <Route path="/comunidad/miembros/nuevo" element={<RegistrarMiembroPage />} />
        <Route path="/calendario-lunar" element={<CalendarioLunarPage />} />
        <Route path="/bodega" element={<Navigate to="/bodega/ingreso-material" replace />} />
        <Route path="/bodega/ingreso-material" element={<IngresoMaterialPage />} />
        <Route path="/bodega/ingreso-herramienta" element={<IngresoHerramientaPage />} />
        <Route path="/bodega/reducir-herramienta" element={<ReducirHerramientaPage />} />
        <Route path="/bodega/ingreso-abono" element={<IngresoAbonoPage />} />
        <Route path="/bodega/reducir-abono" element={<ReducirAbonoPage />} />
        <Route path="/bodega/inventario" element={<InventarioBodegaPage />} />
        <Route path="/saberes-ancestrales" element={<SaberesAncestralesPage />} />
        <Route path="/solicitudes" element={<SolicitudesPage />} />
        <Route path="/huerto/subhuertos" element={<SubhuertosPage />} />
        <Route path="/huerto/siembras" element={<SiembrasHuertoPage />} />
        <Route path="/huerto/siembras/nueva" element={<RegistroSiembraPage />} />
        <Route path="/comunidad/actividades-catalogo" element={<CatalogoActividadesPage />} />
        <Route path="/comunidad/talentos" element={<TalentosComunidadPage />} />
        <Route path="/consulta-miembro" element={<ConsultaMiembroPage />} />
        <Route path="/comunidad/actividades-miembros/nueva" element={<RegistroLaborMiembroPage />} />
        <Route path="/actividades-ancestrales/nueva" element={<NuevaActividadAncestralPage />} />
        <Route path="/actividades-ancestrales/observadas" element={<BandejaObservadasPage />} />
        <Route path="/actividades-ancestrales/:id/subsanar" element={<SubsanarEvidenciaPage />} />
        <Route path="/msp/revision-actividades" element={<RevisionActividadesPage />} />
        <Route path="/msp/foro-moderacion" element={<PanelModeracionForoPage />} />
        <Route path="/referencias" element={<ReferenciasPage />} />
        <Route path="/foro" element={<ForoPage />} />
        <Route path="/foro/registro" element={<RegistroForoPage />} />
        <Route path="/foro/:id" element={<DetalleHiloForoPage />} />
        <Route path="*" element={<NoEncontradaPage />} />
      </Routes>
    </Layout>
  )
}

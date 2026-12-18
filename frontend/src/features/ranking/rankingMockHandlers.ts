import { http, HttpResponse } from 'msw'
import type { RankingComunidad, RankingMiembro } from './types'

export const rankingMiembrosMock: RankingMiembro[] = [
  {
    posicion: 1,
    miembroId: 101,
    nombres: 'Carmen',
    apellidos: 'Chuquimarca',
    nivel: 'MAESTRO',
    puntosTotales: 320,
    totalInsignias: 6,
  },
  {
    posicion: 2,
    miembroId: 102,
    nombres: 'Luis',
    apellidos: 'Guamán',
    nivel: 'OFICIAL',
    puntosTotales: 145,
    totalInsignias: 3,
  },
  {
    posicion: 3,
    miembroId: 103,
    nombres: 'Ana',
    apellidos: 'Tipantuña',
    nivel: 'APRENDIZ',
    puntosTotales: 45,
    totalInsignias: 1,
  },
]

export const rankingMock: RankingComunidad[] = [
  {
    posicion: 1,
    comunidadId: 1,
    nombreComunidad: 'Huerto Comunitario Allpa Kawsay',
    tipoOrganizacion: 'BARRIO',
    provincia: 'Pichincha',
    parroquia: 'Calderón',
    puntosComunidad: 375,
    miembrosActivos: 10,
    puntajeNormalizado: 37.5,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'VERTICAL',
  },
  {
    posicion: 2,
    comunidadId: 2,
    nombreComunidad: 'Chakra Ancestral Sumak Muyu',
    tipoOrganizacion: 'COMITE_LOCAL',
    provincia: 'Imbabura',
    parroquia: 'Otavalo',
    puntosComunidad: 25,
    miembrosActivos: 0,
    puntajeNormalizado: 25,
    tipoHuerto: 'BASICO',
    disenoPrincipal: 'EN_TIERRA',
  },
  {
    posicion: 3,
    comunidadId: 3,
    nombreComunidad: 'Huerto Medicinal Yaku Allpa',
    tipoOrganizacion: 'FAMILIA',
    provincia: 'Azuay',
    parroquia: 'El Valle',
    puntosComunidad: 40,
    miembrosActivos: 2,
    puntajeNormalizado: 20,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'VERTICAL',
  },
  {
    posicion: 4,
    comunidadId: 4,
    nombreComunidad: 'Huerto Verde Esperanza',
    tipoOrganizacion: 'BARRIO',
    provincia: 'Guayas',
    parroquia: 'Chongón',
    puntosComunidad: 100,
    miembrosActivos: 10,
    puntajeNormalizado: 10,
    tipoHuerto: 'BASICO',
    disenoPrincipal: 'COLGANTE',
  },
  {
    posicion: 5,
    comunidadId: 5,
    nombreComunidad: 'Jardín Medicinal Chibuleo',
    tipoOrganizacion: 'COMITE_LOCAL',
    provincia: 'Tungurahua',
    parroquia: 'Pilahuín',
    puntosComunidad: 40,
    miembrosActivos: 4,
    puntajeNormalizado: 10,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'EN_PISO',
  },
  {
    posicion: 6,
    comunidadId: 6,
    nombreComunidad: 'Huerto Agroecológico Sacha Ñan',
    tipoOrganizacion: 'INDIVIDUAL',
    provincia: 'Pastaza',
    parroquia: 'Puyo',
    puntosComunidad: 20,
    miembrosActivos: 2,
    puntajeNormalizado: 10,
    tipoHuerto: null,
    disenoPrincipal: null,
  },
  {
    posicion: 7,
    comunidadId: 7,
    nombreComunidad: 'Semillas Ancestrales de Vilcabamba',
    tipoOrganizacion: 'CONDOMINIO',
    provincia: 'Loja',
    parroquia: 'Vilcabamba',
    puntosComunidad: 30,
    miembrosActivos: 8,
    puntajeNormalizado: 3.75,
    tipoHuerto: 'BASICO',
    disenoPrincipal: 'EN_TIERRA',
  },
]

export const rankingMockHandlers = [
  http.get('*/api/publico/ranking/comunidades', ({ request }) => {
    const parametros = new URL(request.url).searchParams
    const tipoHuerto = parametros.get('tipoHuerto')
    const disenoPrincipal = parametros.get('disenoPrincipal')
    const filtradas = rankingMock.filter(
      (comunidad) =>
        (!tipoHuerto || comunidad.tipoHuerto === tipoHuerto) &&
        (!disenoPrincipal || comunidad.disenoPrincipal === disenoPrincipal),
    )
    return HttpResponse.json(filtradas.map((comunidad, indice) => ({ ...comunidad, posicion: indice + 1 })))
  }),
  http.get('*/api/publico/ranking/miembros', () => HttpResponse.json(rankingMiembrosMock)),
]

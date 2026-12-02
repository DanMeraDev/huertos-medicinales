export type TipoDocumentoLegal = 'TERMINOS' | 'LOPDP' | 'REGLAS_FORO'

export interface SeccionDocumentoLegal {
  subtitulo: string
  parrafos?: string[]
  elementos?: string[]
  parrafosFinales?: string[]
}

export interface DocumentoLegal {
  tipo: TipoDocumentoLegal
  etiquetaEnlace: string
  titulo: string
  vigencia: string
  introduccion?: string
  secciones: SeccionDocumentoLegal[]
  pieContacto?: string
}

export const FECHA_VIGENCIA_LEGAL = '1 de diciembre de 2026'
export const CORREO_CONTACTO_LEGAL = 'contacto@hampimuyu.ec'

export const DOCUMENTOS_LEGALES: Record<TipoDocumentoLegal, DocumentoLegal> = {
  TERMINOS: {
    tipo: 'TERMINOS',
    etiquetaEnlace: 'Términos y Condiciones',
    titulo: 'Términos y Condiciones de uso',
    vigencia: `Versión 1.0 · Vigente desde ${FECHA_VIGENCIA_LEGAL}`,
    secciones: [
      {
        subtitulo: '1. Qué es Hampi Muyu',
        parrafos: [
          'Hampi Muyu es una aplicación web educativa, desarrollada como proyecto académico en la Escuela Politécnica Nacional, que ayuda a las comunidades a crear y cuidar huertos de plantas medicinales y a conservar los saberes ancestrales asociados a ellas, siguiendo los lineamientos del Ministerio de Salud Pública del Ecuador (MSP).',
        ],
      },
      {
        subtitulo: '2. Quién puede usarla',
        parrafos: [
          'Cualquier persona puede consultar, sin crear una cuenta, el catálogo de plantas, los saberes ancestrales, el calendario lunar y el ranking.',
          'Las cuentas de Responsable de Comunidad se crean cuando el MSP aprueba una solicitud de comunidad.',
          'Las cuentas de Técnico MSP y Técnico SIS las crea el equipo técnico del sistema.',
        ],
      },
      {
        subtitulo: '3. Información educativa, no consejo médico',
        parrafos: [
          'La información sobre plantas medicinales es educativa y proviene de fuentes oficiales que se citan en cada ficha. No reemplaza la consulta médica, el diagnóstico ni el tratamiento de un profesional de la salud. Antes de usar una planta con fines medicinales, especialmente en embarazo, lactancia, niñas y niños, personas adultas mayores o con enfermedades, consulte al establecimiento de salud del MSP más cercano. Ante síntomas graves, acuda de inmediato a un servicio de salud.',
        ],
      },
      {
        subtitulo: '4. Compromisos de quien usa la aplicación',
        parrafos: ['Quien usa Hampi Muyu se compromete a:'],
        elementos: [
          'Registrar información verdadera sobre su comunidad, sus miembros, su huerto y sus actividades.',
          'Contar con el consentimiento de las personas que registra como miembros y, en el caso de niñas, niños y adolescentes, con la autorización de su madre, padre o representante legal.',
          'Subir solo fotografías propias o que tenga permiso para compartir, sin imágenes ofensivas ni que expongan a otras personas sin su consentimiento.',
          'Usar la cuenta solo para los fines de la comunidad, sin compartir su contraseña.',
          'No intentar acceder a información de otras comunidades ni alterar el funcionamiento del sistema.',
        ],
      },
      {
        subtitulo: '5. Saberes ancestrales',
        parrafos: [
          'Los saberes ancestrales pertenecen a los pueblos y comunidades que los mantienen. Hampi Muyu los difunde con fines educativos y de conservación, respetando su origen. Nadie puede usarlos desde esta aplicación con fines comerciales.',
        ],
      },
      {
        subtitulo: '6. Puntos, niveles e insignias',
        parrafos: [
          'Los puntos, niveles, insignias y el ranking son un incentivo educativo. No tienen valor económico ni se pueden canjear. Las actividades que otorgan puntos MSP se acreditan solo cuando un Técnico MSP las aprueba.',
        ],
      },
      {
        subtitulo: '7. Suspensión de cuentas',
        parrafos: [
          'El equipo del sistema puede suspender una cuenta que incumpla estos términos, registre información falsa o ponga en riesgo a otras personas o al sistema.',
        ],
      },
      {
        subtitulo: '8. Disponibilidad',
        parrafos: [
          'Hampi Muyu es un proyecto académico. Se procura que funcione de forma continua, pero puede tener interrupciones o cambios sin aviso previo.',
        ],
      },
      {
        subtitulo: '9. Cambios a estos términos',
        parrafos: [
          'Si estos términos cambian, se publicará una nueva versión con su fecha de vigencia y se pedirá aceptarla otra vez.',
        ],
      },
      {
        subtitulo: '10. Ley aplicable',
        parrafos: ['Estos términos se rigen por las leyes de la República del Ecuador.'],
      },
    ],
    pieContacto: `Contacto: ${CORREO_CONTACTO_LEGAL}`,
  },
  LOPDP: {
    tipo: 'LOPDP',
    etiquetaEnlace: 'Protección de Datos (LOPDP)',
    titulo: 'Protección de Datos Personales (LOPDP)',
    vigencia: `Versión 1.0 · Vigente desde ${FECHA_VIGENCIA_LEGAL}`,
    introduccion:
      'Este aviso explica cómo Hampi Muyu trata los datos personales, conforme a la Ley Orgánica de Protección de Datos Personales del Ecuador (Registro Oficial, Quinto Suplemento N.º 459, 26 de mayo de 2021) y su Reglamento General.',
    secciones: [
      {
        subtitulo: '1. Responsable del tratamiento',
        parrafos: [
          `Equipo del proyecto Hampi Muyu (Noctua Solutions) — Escuela Politécnica Nacional. Contacto: ${CORREO_CONTACTO_LEGAL}.`,
        ],
      },
      {
        subtitulo: '2. Qué datos se recogen',
        elementos: [
          'De quien solicita una comunidad y del Responsable de Comunidad: nombres y apellidos, número de cédula, fecha de nacimiento, correo electrónico y teléfono.',
          'De la comunidad y su huerto: nombre, ubicación y datos del huerto.',
          'De los miembros de la comunidad: los datos que registra el Responsable de Comunidad, incluida la fecha de nacimiento, que puede corresponder a niñas, niños y adolescentes.',
          'De las actividades: descripciones, fechas y fotografías de evidencia.',
          'Datos técnicos de la cuenta: correo de acceso y contraseña (guardada cifrada, nunca en texto legible), y la fecha y hora de cada aceptación de estos documentos.',
        ],
      },
      {
        subtitulo: '3. Para qué se usan',
        elementos: [
          'Gestionar la solicitud y la cuenta de la comunidad.',
          'Registrar las actividades del huerto, los miembros, la bodega y los saberes.',
          'Calcular puntos, niveles, insignias y el ranking.',
          'Permitir que el MSP revise y verifique las actividades.',
          'Mostrar información pública sin datos personales (por ejemplo, el nombre de la comunidad en el ranking o el mapa de huertos).',
        ],
        parrafosFinales: ['Los datos no se venden ni se ceden a terceros con fines comerciales.'],
      },
      {
        subtitulo: '4. Base para tratarlos',
        parrafos: [
          'El consentimiento expreso de la persona titular, que se otorga al marcar la casilla de aceptación. La fecha y hora de esa aceptación quedan registradas como evidencia.',
        ],
      },
      {
        subtitulo: '5. Niñas, niños y adolescentes',
        parrafos: [
          'Los datos de miembros menores de edad solo se registran con la autorización de su madre, padre o representante legal, que el Responsable de Comunidad declara tener al registrarlos. Se tratan con especial cuidado, únicamente para los fines de la comunidad, y no se muestran públicamente.',
        ],
      },
      {
        subtitulo: '6. Quién puede ver los datos',
        elementos: [
          'El Responsable de Comunidad ve solo los datos de su propia comunidad.',
          'El Técnico MSP ve lo necesario para revisar solicitudes y actividades.',
          'El Técnico SIS administra las cuentas del sistema.',
        ],
      },
      {
        subtitulo: '7. Cuánto tiempo se guardan',
        parrafos: [
          'Mientras la cuenta o la comunidad estén activas y sean necesarios para los fines descritos. Después se eliminan o se anonimizan, salvo que una ley exija conservarlos.',
        ],
      },
      {
        subtitulo: '8. Cómo se protegen',
        parrafos: [
          'Acceso solo con usuario y contraseña, permisos por rol, contraseñas cifradas y validación de los archivos que se suben.',
        ],
      },
      {
        subtitulo: '9. Derechos de la persona titular',
        parrafos: [
          `Toda persona puede pedir, en cualquier momento: acceso a sus datos, rectificación y actualización, eliminación, oposición a su tratamiento, portabilidad y suspensión del tratamiento, así como retirar su consentimiento. Para hacerlo, escriba a ${CORREO_CONTACTO_LEGAL} indicando su nombre y el derecho que desea ejercer. Si considera que sus derechos no fueron atendidos, puede acudir a la Superintendencia de Protección de Datos Personales del Ecuador.`,
        ],
      },
      {
        subtitulo: '10. Cambios a este aviso',
        parrafos: [
          'Si este aviso cambia, se publicará una nueva versión con su fecha de vigencia y se pedirá aceptarla otra vez.',
        ],
      },
    ],
  },
  REGLAS_FORO: {
    tipo: 'REGLAS_FORO',
    etiquetaEnlace: 'Reglas del Foro',
    titulo: 'Reglas de participación del Foro Comunitario',
    vigencia: `Versión 1.0 · Vigente desde ${FECHA_VIGENCIA_LEGAL}`,
    introduccion:
      'El Foro Comunitario de Hampi Muyu es un espacio para aprender juntos sobre plantas medicinales, huertos y saberes ancestrales. Para que sea útil y seguro para todas las personas, quien participa se compromete a:',
    secciones: [
      {
        subtitulo: '1. Hablar del tema del foro',
        parrafos: [
          'Publicar preguntas y respuestas sobre plantas medicinales, el cuidado del huerto, la siembra, la cosecha y los saberes ancestrales.',
        ],
      },
      {
        subtitulo: '2. No pedir ni dar diagnósticos ni tratamientos',
        parrafos: [
          'El foro y su asistente con inteligencia artificial no reemplazan la consulta médica. No se deben pedir ni dar diagnósticos, recetas, dosis para casos personales ni indicaciones para dejar un tratamiento médico. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano.',
        ],
      },
      {
        subtitulo: '3. Entender cómo responde el asistente',
        parrafos: [
          'El asistente con inteligencia artificial responde solo con la información del catálogo de plantas y saberes de Hampi Muyu, basada en fuentes del MSP. Puede equivocarse y sus respuestas son orientativas. Si una pregunta está fuera de ese tema, o puede ser riesgosa para la salud, el asistente no la responderá y recomendará acudir al MSP.',
        ],
      },
      {
        subtitulo: '4. Respetar a las demás personas',
        parrafos: [
          'Se prohíben los insultos, las burlas, la discriminación y cualquier contenido violento, sexual u ofensivo. Se deben respetar los saberes y las costumbres de cada pueblo y comunidad.',
        ],
      },
      {
        subtitulo: '5. Cuidar los datos personales',
        parrafos: [
          'No publicar números de cédula, teléfonos, direcciones, fotografías de otras personas ni ningún dato que permita identificarlas sin su permiso, en especial de niñas, niños y adolescentes.',
        ],
      },
      {
        subtitulo: '6. No hacer publicidad ni spam',
        parrafos: [
          'No se permite vender productos, promocionar marcas o servicios, publicar enlaces sospechosos ni repetir el mismo mensaje. Cada persona puede enviar hasta 10 mensajes por hora.',
        ],
      },
      {
        subtitulo: '7. Moderación',
        parrafos: [
          'Los mensajes pueden ser revisados por el sistema y por el Técnico MSP. Un mensaje que incumpla estas reglas puede ser ocultado o eliminado. Si una persona incumple las reglas varias veces, su cuenta puede ser suspendida.',
        ],
      },
      {
        subtitulo: '8. Cambios a estas reglas',
        parrafos: [
          'Si estas reglas cambian, se publicará una nueva versión con su fecha de vigencia y se pedirá aceptarla otra vez.',
        ],
      },
    ],
  },
}

export const ORDEN_DOCUMENTOS_LEGALES: TipoDocumentoLegal[] = ['TERMINOS', 'LOPDP', 'REGLAS_FORO']

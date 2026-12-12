package com.huertos.service;

import com.huertos.dto.MedioHuertoResponse;
import com.huertos.dto.RegistrarVideoHuertoRequest;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * Gestiona la galería multimedia (fotografías locales y videos de YouTube) de los huertos comunitarios.
 * Cada huerto admite como máximo 10 elementos ordenados de forma correlativa; el borrado es físico y
 * libera cupo de inmediato sin permitir videos de YouTube duplicados dentro del mismo huerto.
 */
public interface HuertoGaleriaService {

    /**
     * Lista los elementos multimedia del huerto de la comunidad del responsable autenticado, ordenados por orden ascendente.
     *
     * @param correoResponsable correo del responsable autenticado
     * @return lista ordenada de elementos multimedia del huerto
     */
    List<MedioHuertoResponse> listarMiGaleria(String correoResponsable);

    /**
     * Lista públicamente los elementos multimedia del huerto de una comunidad activa, ordenados por orden ascendente.
     *
     * @param comunidadId identificador de la comunidad
     * @return lista ordenada de elementos multimedia del huerto
     */
    List<MedioHuertoResponse> listarGaleriaPublica(Long comunidadId);

    /**
     * Sube una fotografía al huerto del responsable autenticado bajo bloqueo pesimista para garantizar
     * el límite máximo de 10 elementos. Si la transacción se revierte, el archivo guardado se elimina.
     *
     * @param correoResponsable correo del responsable autenticado
     * @param archivo imagen JPG, PNG o WEBP de hasta 5 MB
     * @param descripcion descripción opcional de hasta 200 caracteres
     * @return el elemento multimedia registrado
     */
    MedioHuertoResponse subirFoto(String correoResponsable, MultipartFile archivo, String descripcion);

    /**
     * Registra un video de YouTube en la galería del huerto validando el formato de la URL, extrayendo
     * el identificador de 11 caracteres, evitando duplicados en el mismo huerto y verificando el límite de 10.
     *
     * @param correoResponsable correo del responsable autenticado
     * @param request enlace de YouTube y descripción opcional
     * @return el elemento multimedia registrado
     */
    MedioHuertoResponse registrarVideo(String correoResponsable, RegistrarVideoHuertoRequest request);

    /**
     * Elimina físicamente un elemento multimedia del huerto del responsable autenticado. Si es una
     * fotografía, elimina el archivo en disco después de confirmar la transacción.
     *
     * @param correoResponsable correo del responsable autenticado
     * @param medioId identificador del elemento multimedia
     */
    void eliminar(String correoResponsable, Long medioId);
}

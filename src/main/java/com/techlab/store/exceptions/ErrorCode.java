package com.techlab.store.exceptions;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    // Auth & Permisos
    BAD_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Credenciales inválidas."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "La sesión ha expirado."),
    UNAUTHORIZED_ACCESS(HttpStatus.FORBIDDEN, "No tenés permisos para realizar esta acción."),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "La cuenta se encuentra deshabilitada."),

    // Validación, Carrito & Checkout
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos."),
    EMPTY_CART(HttpStatus.BAD_REQUEST, "El carrito está vacío."),
    CART_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "El ítem no existe en el carrito."),
    OUT_OF_STOCK(HttpStatus.CONFLICT, "El producto no tiene stock disponible."),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT, "No hay stock suficiente para la cantidad solicitada."),
    INVALID_COUPON(HttpStatus.UNPROCESSABLE_ENTITY, "El cupón ingresado no es válido."),
    COUPON_EXPIRED(HttpStatus.UNPROCESSABLE_ENTITY, "El cupón ha expirado."),
    MIN_PURCHASE_NOT_MET(HttpStatus.UNPROCESSABLE_ENTITY, "No se alcanza el monto mínimo para aplicar el beneficio."),
    INVALID_SHIPPING_ADDRESS(HttpStatus.UNPROCESSABLE_ENTITY, "La dirección de envío es incompleta o inválida."),

    // Recursos no encontrados
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "Producto no encontrado."),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Orden no encontrada."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "Usuario no encontrado."),

    // Conflictos
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "El nombre de usuario ya está en uso XD."),    
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "Ya existe una cuenta registrada con ese email."),
    DUPLICATE_SKU(HttpStatus.CONFLICT, "Ya existe un producto con ese SKU."),
    ORDER_ALREADY_PAID(HttpStatus.CONFLICT, "La orden ya fue pagada."),
    ORDER_CANNOT_BE_CANCELLED(HttpStatus.CONFLICT, "La orden no puede cancelarse en su estado actual."),
    PRICE_CHANGED(HttpStatus.CONFLICT, "El precio de uno o más productos cambió. Revisá el carrito."),

    // Pagos
    PAYMENT_FAILED(HttpStatus.PAYMENT_REQUIRED, "No se pudo procesar el pago."),
    PAYMENT_DECLINED(HttpStatus.PAYMENT_REQUIRED, "El pago fue rechazado por el emisor."),
    PAYMENT_GATEWAY_ERROR(HttpStatus.BAD_GATEWAY, "Error de comunicación con la pasarela de pago."),
    REFUND_FAILED(HttpStatus.BAD_GATEWAY, "No se pudo procesar el reembolso."),

    // Rate limit & Servidor
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "Demasiadas solicitudes. Intentá nuevamente en unos minutos."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor."),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Servicio temporalmente no disponible.");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
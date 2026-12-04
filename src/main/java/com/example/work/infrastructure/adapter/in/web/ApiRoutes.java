package com.example.work.infrastructure.adapter.in.web;

/** Rutas base de la API. Para publicar una versión nueva se agrega otra base (por ejemplo V2). */
public final class ApiRoutes {

    public static final String V1 = "/api/v1";
    public static final String PRODUCTS_V1 = V1 + "/products";

    private ApiRoutes() {
    }
}

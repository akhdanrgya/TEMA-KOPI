<?php

use App\Http\Controllers\ProductController;
use Illuminate\Support\Facades\Route;

// Modul 2 (Rico): endpoint 10-15
Route::middleware('auth:sanctum')->group(function () {
    Route::get('/categories', [ProductController::class, 'categories']);
    Route::get('/products', [ProductController::class, 'index']);
    Route::get('/products/{id}', [ProductController::class, 'show'])->whereNumber('id');

    Route::middleware('role:ADMIN')->group(function () {
        Route::post('/products', [ProductController::class, 'store']);
        Route::put('/products/{id}', [ProductController::class, 'update'])->whereNumber('id');
        Route::delete('/products/{id}', [ProductController::class, 'destroy'])->whereNumber('id');
    });
});

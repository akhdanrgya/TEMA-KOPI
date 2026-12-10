<?php

use App\Http\Controllers\OrderController;
use Illuminate\Support\Facades\Route;

// Modul 4 (Faiz): endpoint 21-26
Route::middleware('auth:sanctum')->group(function () {
    Route::get('/orders', [OrderController::class, 'index']);
    Route::get('/orders/{id}', [OrderController::class, 'show'])->whereNumber('id');
    Route::put('/orders/{id}/cancel', [OrderController::class, 'cancel'])->whereNumber('id');
    Route::post('/orders/{id}/payment-proof', [OrderController::class, 'paymentProof'])->whereNumber('id');

    Route::middleware('role:ADMIN')->prefix('admin')->group(function () {
        Route::get('/orders', [OrderController::class, 'adminIndex']);
        Route::put('/orders/{id}/status', [OrderController::class, 'updateStatus'])->whereNumber('id');
    });
});

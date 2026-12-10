<?php

use App\Http\Controllers\CartController;
use Illuminate\Support\Facades\Route;

// Modul 3 (Rey): endpoint 16-20
Route::middleware('auth:sanctum')->group(function () {
    Route::get('/cart', [CartController::class, 'index']);
    Route::post('/cart', [CartController::class, 'store']);
    Route::put('/cart/{productId}', [CartController::class, 'update'])->whereNumber('productId');
    Route::delete('/cart/{productId}', [CartController::class, 'destroy'])->whereNumber('productId');
    Route::post('/checkout', [CartController::class, 'checkout']);
});

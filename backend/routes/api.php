<?php

use App\Models\User;
use Illuminate\Support\Facades\Route;

// Setiap modul punya file route sendiri (PRD Bagian 6).
require __DIR__ . '/api_auth.php';
require __DIR__ . '/api_catalog.php';
require __DIR__ . '/api_cart.php';
require __DIR__ . '/api_order.php';

// KHUSUS PENGEMBANGAN: ambil token tanpa login. WAJIB dihapus pada M3.
if (app()->isLocal()) {
    Route::get('/dev/token/{userId}', function (int $userId) {
        $user = User::findOrFail($userId);

        return response()->json([
            'success' => true,
            'message' => 'Token dev untuk ' . $user->email,
            'data' => ['token' => $user->createToken('dev')->plainTextToken, 'user' => $user],
            'errors' => null,
        ]);
    });
}

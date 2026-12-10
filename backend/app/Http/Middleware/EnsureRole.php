<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

/**
 * Membatasi route berdasarkan role, contoh: ->middleware('role:ADMIN').
 * Token salah role mendapat 403.
 */
class EnsureRole
{
    public function handle(Request $request, Closure $next, string $role): Response
    {
        if ($request->user()?->role !== $role) {
            return response()->json([
                'success' => false,
                'message' => 'Akses ditolak: hanya untuk ' . $role,
                'data' => null,
                'errors' => null,
            ], 403);
        }

        return $next($request);
    }
}

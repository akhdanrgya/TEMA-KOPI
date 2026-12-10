<?php

use App\Http\Middleware\EnsureRole;
use Illuminate\Auth\AuthenticationException;
use Illuminate\Database\Eloquent\ModelNotFoundException;
use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;
use Symfony\Component\HttpKernel\Exception\HttpExceptionInterface;
use Symfony\Component\HttpKernel\Exception\NotFoundHttpException;

// Semua error di /api dikembalikan dengan format JSON seragam.
$json = fn (string $message, int $status, ?array $errors = null) => response()->json([
    'success' => false,
    'message' => $message,
    'data' => null,
    'errors' => $errors,
], $status);

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        commands: __DIR__.'/../routes/console.php',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware): void {
        $middleware->alias(['role' => EnsureRole::class]);
    })
    ->withExceptions(function (Exceptions $exceptions) use ($json): void {
        $isApi = fn (Request $request) => $request->is('api/*');

        $exceptions->render(function (ValidationException $e, Request $request) use ($json, $isApi) {
            if ($isApi($request)) {
                return $json('Validasi gagal', 422, $e->errors());
            }
        });
        $exceptions->render(function (AuthenticationException $e, Request $request) use ($json, $isApi) {
            if ($isApi($request)) {
                return $json('Token tidak valid atau belum login', 401);
            }
        });
        $exceptions->render(function (NotFoundHttpException $e, Request $request) use ($json, $isApi) {
            if ($isApi($request)) {
                return $json($e->getPrevious() instanceof ModelNotFoundException
                    ? 'Data tidak ditemukan'
                    : 'Endpoint tidak ditemukan', 404);
            }
        });
        $exceptions->render(function (HttpExceptionInterface $e, Request $request) use ($json, $isApi) {
            if ($isApi($request)) {
                return $json($e->getMessage() ?: 'Terjadi kesalahan', $e->getStatusCode());
            }
        });
        $exceptions->render(function (Throwable $e, Request $request) use ($json, $isApi) {
            if ($isApi($request) && ! config('app.debug')) {
                return $json('Terjadi kesalahan pada server', 500);
            }
        });
    })->create();

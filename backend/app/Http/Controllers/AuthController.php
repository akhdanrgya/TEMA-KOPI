<?php

namespace App\Http\Controllers;

use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\Rule;

class AuthController extends Controller
{
    // POST /api/register (endpoint 1). Akun baru selalu BUYER; ADMIN dibuat lewat seeder.
    public function register(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'max:150', 'unique:users,email'],
            'phone' => ['required', 'regex:/^(\+62|62|0)8[0-9]{7,12}$/'],
            'password' => ['required', 'string', 'min:8'],
        ], [
            'email.unique' => 'Email sudah terdaftar',
            'phone.regex' => 'Format nomor HP tidak valid (contoh 081234567890)',
        ]);

        $user = User::create($data + ['role' => User::ROLE_BUYER]);

        return $this->ok([
            'token' => $user->createToken('android')->plainTextToken,
            'user' => $user,
        ], 'Registrasi berhasil', 201);
    }

    // POST /api/login (endpoint 2). Field "email" boleh berisi email atau nomor HP.
    public function login(Request $request): JsonResponse
    {
        $data = $request->validate([
            'email' => ['required', 'string'],
            'password' => ['required', 'string'],
        ]);

        $user = User::where('email', $data['email'])->orWhere('phone', $data['email'])->first();

        if (! $user || ! Hash::check($data['password'], $user->password)) {
            return $this->fail('Email/nomor HP atau kata sandi salah', 401);
        }

        return $this->ok([
            'token' => $user->createToken('android')->plainTextToken,
            'user' => $user,
        ], 'Login berhasil');
    }

    // POST /api/logout (endpoint 3): mencabut token yang sedang dipakai.
    public function logout(Request $request): JsonResponse
    {
        $request->user()->currentAccessToken()->delete();

        return $this->ok(null, 'Logout berhasil');
    }

    // GET /api/profile (endpoint 4)
    public function profile(Request $request): JsonResponse
    {
        return $this->ok($request->user(), 'Profil berhasil dimuat');
    }

    // PUT /api/profile (endpoint 5). Password opsional; jika diisi harus disertai password lama.
    public function updateProfile(Request $request): JsonResponse
    {
        $user = $request->user();

        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'max:150', Rule::unique('users', 'email')->ignore($user->id)],
            'phone' => ['required', 'regex:/^(\+62|62|0)8[0-9]{7,12}$/'],
            'current_password' => ['required_with:password', 'nullable', 'string'],
            'password' => ['nullable', 'string', 'min:8'],
        ], [
            'email.unique' => 'Email sudah dipakai akun lain',
            'phone.regex' => 'Format nomor HP tidak valid (contoh 081234567890)',
        ]);

        if (! empty($data['password'])) {
            if (! Hash::check($data['current_password'], $user->password)) {
                return $this->fail('Validasi gagal', 422, ['current_password' => ['Kata sandi lama salah']]);
            }
        } else {
            unset($data['password']);
        }
        unset($data['current_password']);

        $user->update($data);

        return $this->ok($user->fresh(), 'Profil berhasil diperbarui');
    }
}

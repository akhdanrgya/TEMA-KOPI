<?php

namespace App\Http\Controllers;

use App\Models\Address;
use App\Models\Order;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class AddressController extends Controller
{
    private const RULES = [
        'recipient' => ['required', 'string', 'max:100'],
        'phone' => ['required', 'regex:/^(\+62|62|0)8[0-9]{7,12}$/'],
        'full_address' => ['required', 'string', 'max:500'],
        'city' => ['required', 'string', 'max:100'],
        'postal_code' => ['required', 'digits:5'],
    ];

    private const MESSAGES = [
        'phone.regex' => 'Format nomor HP tidak valid (contoh 081234567890)',
        'postal_code.digits' => 'Kode pos harus 5 digit',
    ];

    // GET /api/addresses (endpoint 6)
    public function index(Request $request): JsonResponse
    {
        return $this->ok($request->user()->addresses()->latest('id')->get(), 'Daftar alamat berhasil dimuat');
    }

    // POST /api/addresses (endpoint 7)
    public function store(Request $request): JsonResponse
    {
        $address = $request->user()->addresses()->create($request->validate(self::RULES, self::MESSAGES));

        return $this->ok($address, 'Alamat berhasil ditambahkan', 201);
    }

    // PUT /api/addresses/{id} (endpoint 8)
    public function update(Request $request, int $id): JsonResponse
    {
        $address = $this->ownedAddress($request, $id);
        $address->update($request->validate(self::RULES, self::MESSAGES));

        return $this->ok($address, 'Alamat berhasil diperbarui');
    }

    // DELETE /api/addresses/{id} (endpoint 9)
    public function destroy(Request $request, int $id): JsonResponse
    {
        $address = $this->ownedAddress($request, $id);

        // Alamat yang sudah dipakai pesanan tidak boleh dihapus (FK orders.address_id).
        if (Order::where('address_id', $address->id)->exists()) {
            return $this->fail('Alamat sudah dipakai pada pesanan dan tidak bisa dihapus', 422);
        }

        $address->delete();

        return $this->ok(null, 'Alamat berhasil dihapus');
    }

    // Hanya alamat milik user sendiri; alamat orang lain dianggap tidak ada (404).
    private function ownedAddress(Request $request, int $id): Address
    {
        return $request->user()->addresses()->findOrFail($id);
    }
}

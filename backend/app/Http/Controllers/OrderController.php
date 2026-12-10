<?php

namespace App\Http\Controllers;

use App\Models\Order;
use App\Models\Product;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class OrderController extends Controller
{
    // GET /api/orders (endpoint 21)
    public function index(Request $request): JsonResponse
    {
        $orders = $request->user()->orders()->with('items')->latest('id')->get();

        return $this->ok($orders, 'Riwayat pesanan berhasil dimuat');
    }

    // GET /api/orders/{id} (endpoint 22). Admin boleh melihat pesanan siapa pun.
    public function show(Request $request, int $id): JsonResponse
    {
        return $this->ok($this->findOrder($request, $id)->load('items', 'address', 'user'), 'Detail pesanan berhasil dimuat');
    }

    // PUT /api/orders/{id}/cancel (endpoint 23): hanya pesanan PENDING milik sendiri.
    public function cancel(Request $request, int $id): JsonResponse
    {
        $order = $request->user()->orders()->findOrFail($id);

        if ($order->status !== 'PENDING') {
            return $this->fail('Hanya pesanan berstatus PENDING yang bisa dibatalkan', 422);
        }

        $this->cancelAndRestock($order);

        return $this->ok($order->fresh('items', 'address'), 'Pesanan dibatalkan');
    }

    // POST /api/orders/{id}/payment-proof (endpoint 24, multipart field "image")
    public function paymentProof(Request $request, int $id): JsonResponse
    {
        $order = $request->user()->orders()->findOrFail($id);
        $request->validate([
            'image' => ['required', 'image', 'mimes:jpg,jpeg,png,webp', 'max:2048'],
        ]);

        if ($order->payment_method !== 'TRANSFER' || $order->status !== 'PENDING') {
            return $this->fail('Bukti bayar hanya untuk pesanan transfer yang masih PENDING', 422);
        }

        if ($order->payment_proof_path) {
            Storage::disk('public')->delete($order->payment_proof_path);
        }
        $order->update(['payment_proof_path' => $request->file('image')->store('payment_proofs', 'public')]);

        return $this->ok($order->fresh('items', 'address'), 'Bukti pembayaran berhasil diunggah');
    }

    // GET /api/admin/orders?status= (endpoint 25, admin)
    public function adminIndex(Request $request): JsonResponse
    {
        $request->validate(['status' => ['nullable', 'in:' . implode(',', Order::STATUSES)]]);

        $orders = Order::with('items', 'user:id,name,phone')
            ->when($request->filled('status'), fn ($q) => $q->where('status', $request->status))
            ->latest('id')
            ->get();

        return $this->ok($orders, 'Daftar pesanan berhasil dimuat');
    }

    // PUT /api/admin/orders/{id}/status (endpoint 26, admin) dengan validasi transisi.
    public function updateStatus(Request $request, int $id): JsonResponse
    {
        $order = Order::findOrFail($id);
        $data = $request->validate(['status' => ['required', 'in:' . implode(',', Order::STATUSES)]]);

        $allowed = Order::TRANSITIONS[$order->status];
        if (! in_array($data['status'], $allowed, true)) {
            return $this->fail('Validasi gagal', 422, [
                'status' => ["Status {$order->status} tidak bisa diubah menjadi {$data['status']}"],
            ]);
        }

        if ($data['status'] === 'CANCELLED') {
            $this->cancelAndRestock($order);
        } else {
            $order->update($data);
        }

        return $this->ok($order->fresh('items', 'address', 'user'), 'Status pesanan diperbarui');
    }

    private function findOrder(Request $request, int $id): Order
    {
        $user = $request->user();

        return $user->isAdmin() ? Order::findOrFail($id) : $user->orders()->findOrFail($id);
    }

    // Pembatalan mengembalikan stok produk yang sudah dikurangi saat checkout.
    private function cancelAndRestock(Order $order): void
    {
        DB::transaction(function () use ($order) {
            foreach ($order->items as $item) {
                if ($item->product_id) {
                    Product::whereKey($item->product_id)->increment('stock_kg', $item->quantity_kg);
                }
            }
            $order->update(['status' => 'CANCELLED']);
        });
    }
}

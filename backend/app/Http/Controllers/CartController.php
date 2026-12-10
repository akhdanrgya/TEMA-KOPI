<?php

namespace App\Http\Controllers;

use App\Models\CartItem;
use App\Models\Order;
use App\Models\Product;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class CartController extends Controller
{
    private const MIN_KG = 1;

    // GET /api/cart (endpoint 16)
    public function index(Request $request): JsonResponse
    {
        return $this->ok($this->summary($request->user()), 'Keranjang berhasil dimuat');
    }

    // POST /api/cart (endpoint 17). Produk yang sudah ada di keranjang ditambah jumlahnya.
    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'product_id' => ['required', 'integer', 'exists:products,id'],
            'quantity_kg' => ['required', 'integer', 'min:' . self::MIN_KG],
        ]);

        $user = $request->user();
        $product = Product::findOrFail($data['product_id']);
        $item = $user->cartItems()->firstOrNew(['product_id' => $product->id]);
        $newQty = ($item->quantity_kg ?? 0) + $data['quantity_kg'];

        if ($newQty > $product->stock_kg) {
            return $this->stockError($product);
        }

        $item->quantity_kg = $newQty;
        $item->save();

        return $this->ok($this->summary($user), 'Produk ditambahkan ke keranjang', 201);
    }

    // PUT /api/cart/{product_id} (endpoint 18)
    public function update(Request $request, int $productId): JsonResponse
    {
        $data = $request->validate([
            'quantity_kg' => ['required', 'integer', 'min:' . self::MIN_KG],
        ]);

        $user = $request->user();
        $item = $user->cartItems()->where('product_id', $productId)->firstOrFail();

        if ($data['quantity_kg'] > $item->product->stock_kg) {
            return $this->stockError($item->product);
        }

        $item->update($data);

        return $this->ok($this->summary($user), 'Jumlah diperbarui');
    }

    // DELETE /api/cart/{product_id} (endpoint 19)
    public function destroy(Request $request, int $productId): JsonResponse
    {
        $user = $request->user();
        $user->cartItems()->where('product_id', $productId)->firstOrFail()->delete();

        return $this->ok($this->summary($user), 'Item dihapus dari keranjang');
    }

    // POST /api/checkout (endpoint 20)
    // Satu transaksi: buat orders + order_items, kurangi stok, kosongkan keranjang.
    public function checkout(Request $request): JsonResponse
    {
        $user = $request->user();
        $data = $request->validate([
            'address_id' => ['required', 'integer'],
            'payment_method' => ['required', 'in:TRANSFER,COD'],
            'notes' => ['nullable', 'string', 'max:500'],
        ]);

        if (! $user->addresses()->whereKey($data['address_id'])->exists()) {
            return $this->fail('Validasi gagal', 422, ['address_id' => ['Alamat tidak ditemukan']]);
        }

        return DB::transaction(function () use ($user, $data) {
            $items = $user->cartItems()->with('product')->get();
            if ($items->isEmpty()) {
                return $this->fail('Keranjang masih kosong', 422);
            }

            // Kunci baris produk supaya dua checkout bersamaan tidak menjual stok yang sama.
            $products = Product::whereIn('id', $items->pluck('product_id'))->lockForUpdate()->get()->keyBy('id');
            $errors = [];
            foreach ($items as $item) {
                $product = $products[$item->product_id];
                if ($item->quantity_kg > $product->stock_kg) {
                    $errors['product_' . $product->id] = ["Stok {$product->name} tersisa {$product->stock_kg} kg"];
                }
            }
            if ($errors) {
                return $this->fail('Stok tidak mencukupi', 422, $errors);
            }

            $order = Order::create([
                'user_id' => $user->id,
                'address_id' => $data['address_id'],
                'payment_method' => $data['payment_method'],
                'notes' => $data['notes'] ?? null,
                'total_price' => $items->sum(fn ($i) => $i->quantity_kg * $products[$i->product_id]->price_per_kg),
                'status' => 'PENDING',
            ]);

            foreach ($items as $item) {
                $product = $products[$item->product_id];
                $order->items()->create([
                    'product_id' => $product->id,
                    'product_name' => $product->name,
                    'price_per_kg' => $product->price_per_kg,
                    'quantity_kg' => $item->quantity_kg,
                ]);
                $product->decrement('stock_kg', $item->quantity_kg);
            }

            $user->cartItems()->delete();

            return $this->ok($order->load('items', 'address'), 'Pesanan berhasil dibuat', 201);
        });
    }

    private function summary(User $user): array
    {
        $items = $user->cartItems()->with('product.category')->orderBy('id')->get()
            ->map(fn (CartItem $i) => $i->setAttribute('subtotal', $i->quantity_kg * $i->product->price_per_kg));

        return [
            'items' => $items,
            'total_kg' => $items->sum('quantity_kg'),
            'total_price' => $items->sum('subtotal'),
        ];
    }

    private function stockError(Product $product): JsonResponse
    {
        return $this->fail('Validasi gagal', 422, [
            'quantity_kg' => ["Stok {$product->name} tersisa {$product->stock_kg} kg"],
        ]);
    }
}

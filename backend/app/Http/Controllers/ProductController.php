<?php

namespace App\Http\Controllers;

use App\Models\Category;
use App\Models\Product;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class ProductController extends Controller
{
    // GET /api/categories (endpoint 10)
    public function categories(): JsonResponse
    {
        return $this->ok(Category::orderBy('id')->get(), 'Kategori berhasil dimuat');
    }

    // GET /api/products?search=&category_id=&sort= (endpoint 11)
    // sort=price_asc / price_desc adalah fitur CAT-07 (Could Have).
    public function index(Request $request): JsonResponse
    {
        $request->validate([
            'category_id' => ['nullable', 'integer'],
            'sort' => ['nullable', 'in:price_asc,price_desc'],
        ]);

        $products = Product::with('category')
            ->when($request->filled('search'), fn ($q) => $q->where('name', 'like', '%' . $request->search . '%'))
            ->when($request->filled('category_id'), fn ($q) => $q->where('category_id', $request->category_id))
            ->when($request->sort === 'price_asc', fn ($q) => $q->orderBy('price_per_kg'))
            ->when($request->sort === 'price_desc', fn ($q) => $q->orderByDesc('price_per_kg'))
            ->orderBy('id')
            ->get();

        return $this->ok($products, 'Produk berhasil dimuat');
    }

    // GET /api/products/{id} (endpoint 12)
    public function show(int $id): JsonResponse
    {
        return $this->ok(Product::with('category')->findOrFail($id), 'Detail produk berhasil dimuat');
    }

    // POST /api/products (endpoint 13, admin, multipart dengan field "image")
    public function store(Request $request): JsonResponse
    {
        $data = $request->validate($this->rules(true));

        if ($request->hasFile('image')) {
            $data['image_path'] = $request->file('image')->store('products', 'public');
        }
        unset($data['image']);

        $product = Product::create($data);

        return $this->ok($product->load('category'), 'Produk berhasil ditambahkan', 201);
    }

    // PUT /api/products/{id} (endpoint 14, admin)
    // Untuk mengganti gambar, Android mengirim POST multipart dengan _method=PUT
    // karena PHP tidak membaca body multipart pada request PUT.
    public function update(Request $request, int $id): JsonResponse
    {
        $product = Product::findOrFail($id);
        $data = $request->validate($this->rules(false));

        if ($request->hasFile('image')) {
            if ($product->image_path) {
                Storage::disk('public')->delete($product->image_path);
            }
            $data['image_path'] = $request->file('image')->store('products', 'public');
        }
        unset($data['image']);

        $product->update($data);

        return $this->ok($product->fresh('category'), 'Produk berhasil diperbarui');
    }

    // DELETE /api/products/{id} (endpoint 15, admin)
    public function destroy(int $id): JsonResponse
    {
        $product = Product::findOrFail($id);
        if ($product->image_path) {
            Storage::disk('public')->delete($product->image_path);
        }
        $product->delete();

        return $this->ok(null, 'Produk berhasil dihapus');
    }

    private function rules(bool $creating): array
    {
        $required = $creating ? 'required' : 'sometimes';

        return [
            'category_id' => [$required, 'integer', 'exists:categories,id'],
            'name' => [$required, 'string', 'max:150'],
            'price_per_kg' => [$required, 'integer', 'min:1000'],
            'stock_kg' => [$required, 'integer', 'min:0'],
            'description' => ['nullable', 'string', 'max:2000'],
            'image' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:2048'],
        ];
    }
}

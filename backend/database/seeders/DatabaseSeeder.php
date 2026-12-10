<?php

namespace Database\Seeders;

use App\Models\Address;
use App\Models\Category;
use App\Models\Order;
use App\Models\Product;
use App\Models\User;
use Illuminate\Database\Seeder;

/**
 * Data awal TEMA. Akun uji (khusus pengembangan lokal):
 *   ADMIN : admin@tema.id     / admin12345
 *   BUYER : roastery@tema.id  / password123
 *   BUYER : kafe@tema.id      / password123
 */
class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $admin = User::create([
            'name' => 'Admin TEMA', 'email' => 'admin@tema.id', 'phone' => '087779339021',
            'password' => 'admin12345', 'role' => 'ADMIN',
        ]);
        $buyer = User::create([
            'name' => 'Rico Roastery', 'email' => 'roastery@tema.id', 'phone' => '081234567890',
            'password' => 'password123', 'role' => 'BUYER',
        ]);
        $buyer2 = User::create([
            'name' => 'Kafe Senja', 'email' => 'kafe@tema.id', 'phone' => '081298765432',
            'password' => 'password123', 'role' => 'BUYER',
        ]);

        $address = Address::create([
            'user_id' => $buyer->id, 'recipient' => 'Rico Roastery', 'phone' => '081234567890',
            'full_address' => 'Jl. Kopi Nusantara No. 18, Coblong', 'city' => 'Kota Bandung', 'postal_code' => '40115',
        ]);
        Address::create([
            'user_id' => $buyer->id, 'recipient' => 'Gudang Rico Roastery', 'phone' => '081234567891',
            'full_address' => 'Jl. Dago Atas No. 7, Cimenyan', 'city' => 'Kabupaten Bandung', 'postal_code' => '40191',
        ]);
        $address2 = Address::create([
            'user_id' => $buyer2->id, 'recipient' => 'Kafe Senja', 'phone' => '081298765432',
            'full_address' => 'Jl. Braga No. 21, Sumur Bandung', 'city' => 'Kota Bandung', 'postal_code' => '40111',
        ]);

        $cats = collect(['Natural', 'Anaerob', 'Fully Washed', 'Semi Washed'])
            ->mapWithKeys(fn ($name) => [$name => Category::create(['name' => $name])]);

        // Harga per kg sesuai price list TEMA.
        $natural = Product::create([
            'category_id' => $cats['Natural']->id, 'name' => 'Arabica Natural Klasik',
            'price_per_kg' => 180000, 'stock_kg' => 50,
            'description' => 'Catatan rasa: berry, cacao, manis panjang. Biji dijemur utuh bersama kulit buahnya.',
        ]);
        $anaerob = Product::create([
            'category_id' => $cats['Anaerob']->id, 'name' => 'Arabica Anaerob',
            'price_per_kg' => 200000, 'stock_kg' => 42,
            'description' => 'Fermentasi anaerob terkontrol 72 jam. Catatan rasa: tropical fruit, winey, cacao nib, clean finish.',
        ]);
        $washed = Product::create([
            'category_id' => $cats['Fully Washed']->id, 'name' => 'Arabica Fully Washed',
            'price_per_kg' => 160000, 'stock_kg' => 60,
            'description' => 'Proses cuci penuh, profil bersih dan cerah. Catatan rasa: citrus dan floral.',
        ]);
        $semi = Product::create([
            'category_id' => $cats['Semi Washed']->id, 'name' => 'Arabica Semi Washed',
            'price_per_kg' => 155000, 'stock_kg' => 55,
            'description' => 'Giling basah khas Nusantara, body tebal. Catatan rasa: herbal dan rempah.',
        ]);

        // Pesanan contoh untuk modul Order (stok di atas sudah memperhitungkan pesanan ini).
        $this->order($buyer, $address, 'TRANSFER', 'PROCESSING', [[$anaerob, 1], [$natural, 1]]);
        $this->order($buyer, $address, 'COD', 'SHIPPED', [[$washed, 2]]);
        $this->order($buyer, $address, 'TRANSFER', 'DONE', [[$semi, 1]]);
        $this->order($buyer2, $address2, 'TRANSFER', 'PENDING', [[$natural, 3]], 'Mohon dikemas per 1 kg');
    }

    private function order(User $user, Address $address, string $method, string $status, array $lines, ?string $notes = null): void
    {
        $order = Order::create([
            'user_id' => $user->id, 'address_id' => $address->id, 'payment_method' => $method,
            'status' => $status, 'notes' => $notes,
            'total_price' => collect($lines)->sum(fn ($l) => $l[0]->price_per_kg * $l[1]),
        ]);
        foreach ($lines as [$product, $qty]) {
            $order->items()->create([
                'product_id' => $product->id, 'product_name' => $product->name,
                'price_per_kg' => $product->price_per_kg, 'quantity_kg' => $qty,
            ]);
        }
    }
}

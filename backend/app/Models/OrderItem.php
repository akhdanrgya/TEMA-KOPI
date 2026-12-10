<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class OrderItem extends Model
{
    protected $fillable = ['order_id', 'product_id', 'product_name', 'price_per_kg', 'quantity_kg'];

    protected $hidden = ['created_at', 'updated_at'];

    protected function casts(): array
    {
        return ['price_per_kg' => 'integer', 'quantity_kg' => 'integer'];
    }

    public function product(): BelongsTo
    {
        return $this->belongsTo(Product::class);
    }
}

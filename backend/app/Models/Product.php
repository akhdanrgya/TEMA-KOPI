<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Support\Facades\Storage;

class Product extends Model
{
    protected $fillable = ['category_id', 'name', 'price_per_kg', 'stock_kg', 'description', 'image_path'];

    protected $hidden = ['created_at', 'updated_at'];

    // image_url dikirim ke Android supaya Coil bisa langsung memuat gambar.
    protected $appends = ['image_url'];

    protected function casts(): array
    {
        return ['price_per_kg' => 'integer', 'stock_kg' => 'integer', 'category_id' => 'integer'];
    }

    public function category(): BelongsTo
    {
        return $this->belongsTo(Category::class);
    }

    public function getImageUrlAttribute(): ?string
    {
        return $this->image_path ? Storage::disk('public')->url($this->image_path) : null;
    }
}

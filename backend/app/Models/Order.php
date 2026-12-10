<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Support\Facades\Storage;

class Order extends Model
{
    public const STATUSES = ['PENDING', 'PAID', 'PROCESSING', 'SHIPPED', 'DONE', 'CANCELLED'];

    // Transisi status yang boleh dilakukan admin (validasi transisi, M2 Faiz).
    public const TRANSITIONS = [
        'PENDING' => ['PAID', 'CANCELLED'],
        'PAID' => ['PROCESSING', 'CANCELLED'],
        'PROCESSING' => ['SHIPPED'],
        'SHIPPED' => ['DONE'],
        'DONE' => [],
        'CANCELLED' => [],
    ];

    protected $fillable = ['user_id', 'address_id', 'payment_method', 'total_price', 'status', 'notes', 'payment_proof_path'];

    protected $hidden = ['updated_at'];

    protected $appends = ['payment_proof_url'];

    protected function casts(): array
    {
        return ['total_price' => 'integer'];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function address(): BelongsTo
    {
        return $this->belongsTo(Address::class);
    }

    public function items(): HasMany
    {
        return $this->hasMany(OrderItem::class);
    }

    public function getPaymentProofUrlAttribute(): ?string
    {
        return $this->payment_proof_path ? Storage::disk('public')->url($this->payment_proof_path) : null;
    }
}

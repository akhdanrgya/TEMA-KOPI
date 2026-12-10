<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('orders', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->foreignId('address_id')->constrained()->restrictOnDelete();
            $table->enum('payment_method', ['TRANSFER', 'COD']);
            $table->unsignedBigInteger('total_price');
            $table->enum('status', ['PENDING', 'PAID', 'PROCESSING', 'SHIPPED', 'DONE', 'CANCELLED'])->default('PENDING');
            $table->text('notes')->nullable();
            $table->string('payment_proof_path')->nullable();
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('orders');
    }
};

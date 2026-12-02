package com.minishop.product.application.command;

public record CreateProductCommand(String name, String price, int stock) {
} 

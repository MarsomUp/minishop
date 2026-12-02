package com.minishop.product.application.command;

public record ChangeProductStatusCommand(long productId, String status) {
    
}

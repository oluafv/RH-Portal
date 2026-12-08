package br.com.oluaProject.NewProject.dto;

public record LoginResponse(

        String token,
        String username,
        String role

) {
}

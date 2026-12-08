package br.com.oluaProject.NewProject.controller;

import br.com.oluaProject.NewProject.dto.LoginRequest;
import br.com.oluaProject.NewProject.dto.LoginResponse;
import br.com.oluaProject.NewProject.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
@AllArgsConstructor
public class AuthController {

    private final AuthenticationManager auth;
    private final JwtService jwt;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        // Cria um novo token para autenticacao com o user passado, autentica o mesmo e devolve o token e codigo 200 OK
        UsernamePasswordAuthenticationToken user = new UsernamePasswordAuthenticationToken(request.username(), request.password());
        Authentication authUser = auth.authenticate(user);
        UserDetails userDetails = (UserDetails) authUser.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        String token = jwt.generateToken(userDetails);
        return ResponseEntity.ok(new LoginResponse(token, userDetails.getUsername(), role));



    }


}

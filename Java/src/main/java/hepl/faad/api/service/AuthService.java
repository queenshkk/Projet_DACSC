package hepl.faad.api.service;

import hepl.faad.api.dto.LoginRequest;
import hepl.faad.api.dto.RegisterRequest;
import hepl.faad.api.exception.BadRequestException;
import hepl.faad.api.exception.UnauthorizedException;
import hepl.faad.api.repository.ClientRepository;
import hepl.faad.api.auth.TokenManager;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Client;

public class AuthService {
    private final ClientRepository clientRepository;
    private final TokenManager tokenManager;

    public AuthService(ClientRepository clientRepository, TokenManager tokenManager)
    {
        this.clientRepository = clientRepository;
        this.tokenManager = tokenManager;
    }

    public Client register(RegisterRequest request)
    {
        validateRegisterRequest(request);

        Trace.log("SERVICE", "AuthService.register() -> appel de ClientRepository.register");

        Client client = clientRepository.register( request.getLastName().trim(), request.getFirstName().trim());

        Trace.log("SERVICE", "Client créé -> retour au Controller");

        return client;
    }

    public String login(LoginRequest request)
    {
        validateLoginRequest(request);

        Trace.log("SERVICE", "AuthService.login() -> vérification via ClientRepository");

        Client client = clientRepository.findById(request.getClientNumber())
                .orElseThrow(() -> new UnauthorizedException("Identifiants incorrects"));

        if (!request.getLastName().trim().equals(client.getLastName()) ||
                !request.getFirstName().trim().equals(client.getFirstName()))
        {
            throw new UnauthorizedException("Identifiants incorrects");
        }

        String token = tokenManager.createToken(client.getId());

        Trace.log("SERVICE", "Authentification réussie -> création d'un token");

        return token;
    }

    public void logout(String token)
    {
        if (tokenManager.getUserId(token) == null)
        {
            throw new UnauthorizedException("Token invalide");
        }

        Trace.log("SERVICE", "AuthService.logout() -> suppression du token");

        tokenManager.removeToken(token);
    }

    public Integer getNumeroClient(String token)
    {
        return tokenManager.getUserId(token);
    }

    private void validateRegisterRequest(RegisterRequest request)
    {
        if (request == null ||
                request.getLastName() == null ||
                request.getLastName().isBlank() ||
                request.getFirstName() == null ||
                request.getFirstName().isBlank())
        {
            throw new BadRequestException("Nom ou prenom manquant");
        }
    }

    private void validateLoginRequest(LoginRequest request)
    {
        if (request == null ||
                request.getLastName() == null ||
                request.getLastName().isBlank() ||
                request.getFirstName() == null ||
                request.getFirstName().isBlank() ||
                request.getClientNumber() == null ||
                request.getClientNumber() <= 0)
        {
            throw new BadRequestException("Identifiants manquants ou invalides");
        }
    }
}

package hepl.faad.api.service;

import hepl.faad.api.repository.ClientRepository;
import hepl.faad.api.util.TokenManager;
import hepl.faad.model.entity.Client;

public class AuthService {
    private final ClientRepository repository;
    private final TokenManager tokenManager;

    public AuthService(ClientRepository repository, TokenManager tokenManager)
    {
        this.repository = repository;
        this.tokenManager = tokenManager;
    }

    public Client inscrire(String nom, String prenom)
    {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank())
        {
            throw new IllegalArgumentException("Nom ou prénom manquant");
        }

        Client client = repository.inscrire(nom, prenom);

        if (client == null || client.getId() == null)
        {
            throw new IllegalStateException("Inscription impossible");
        }

        return client;
    }

    public Client connecter(String nom, String prenom, Integer numeroClient)
    {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank() || numeroClient == null)
        {
            throw new IllegalArgumentException("Identifiants manquants");
        }

        Client client = repository.rechercherParId(numeroClient);

        if (client == null || !nom.equals(client.getLastName()) || !prenom.equals(client.getFirstName()))
        {
            throw new IllegalArgumentException("Identifiants incorrects");
        }

        return client;
    }

    public String creerToken(Client client)
    {
        return tokenManager.creerToken(client.getId());
    }

    public void deconnecter(String token)
    {
        tokenManager.supprimerToken(token);
    }

    public boolean tokenValide(String token)
    {
        return tokenManager.verifierToken(token) != null;
    }

    public Integer getNumeroClient(String token)
    {
        return tokenManager.verifierToken(token);
    }
}

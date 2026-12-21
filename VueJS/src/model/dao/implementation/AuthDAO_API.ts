import type { AuthAccessLayer } from '../AuthAccessLayer'
import type { Client } from '../../entity/Client'

export class AuthDAO_API implements AuthAccessLayer {

    //private API_ENDPOINT: string = "http://localhost:8080/api/auth"
    private API_ENDPOINT: string = "https://localhost:8443/api/auth"

    public async register(lastName: string, firstName: string): Promise<Client> {

        const res = await fetch(`${this.API_ENDPOINT}/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                lastName: lastName,
                firstName: firstName
            })
        })

        if (res.ok) {
            const client: Client = await res.json()
            return client
        }
        else {
            throw new Error("Inscription impossible")
        }
    }

    public async login(lastName: string, firstName: string,clientNumber: number): Promise<string> {

        const res = await fetch(`${this.API_ENDPOINT}/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                lastName: lastName,
                firstName: firstName,
                clientNumber: clientNumber
            })
        })

        if (res.ok) {
            const data = await res.json()
            return data.token
        }
        else {
            throw new Error("Identifiants incorrects")
        }
    }

    public async logout(token: string): Promise<void> {

        const res = await fetch(`${this.API_ENDPOINT}/logout`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })

        if (!res.ok) {
            throw new Error("Deconnexion impossible")
        }
    }
}
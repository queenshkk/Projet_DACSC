import type { CaddyAccessLayer } from '../CaddyAccessLayer'
import type { CaddyItem } from '../../entity/CaddyItem'

export class CaddyDAO_API implements CaddyAccessLayer {

    private articles: Array<CaddyItem>
    //private API_ENDPOINT: string = "http://localhost:8080/api/cart"
    private API_ENDPOINT: string = "https://localhost:8443/api/cart"

    constructor() {
        this.articles = []
    }

    public getList(): Array<CaddyItem> {
        return this.articles
    }

    public async load(token: string): Promise<Array<CaddyItem>> {

        const res = await fetch(this.API_ENDPOINT, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })

        if (res.ok) {
            this.articles = await res.json()
        }
        else {
            throw new Error("Erreur lors de la lecture du panier")
        }

        return this.articles
    }

    public async addCaddy(token: string, bookId: number, quantity: number): Promise<void> {

        const res = await fetch(`${this.API_ENDPOINT}/items`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({
                bookId: bookId,
                quantity: quantity
            })
        })

        if (!res.ok) {
            throw new Error("Impossible d'ajouter le livre au panier")
        }
    }

    public async updateQuantity(token: string, bookId: number, quantity: number): Promise<void> {

        const res = await fetch(`${this.API_ENDPOINT}/items/${bookId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({
                quantity: quantity
            })
        })

        if (!res.ok) {
            throw new Error("Impossible de modifier la quantite")
        }
    }

    public async deleteCaddy(token: string, bookId: number): Promise<void> {

        const res = await fetch(`${this.API_ENDPOINT}/items/${bookId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })

        if (!res.ok) {
            throw new Error("Impossible de supprimer le livre")
        }
    }

    public async cleanCaddy(token: string): Promise<void> {

        const res = await fetch(this.API_ENDPOINT, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })

        if (!res.ok) {
            throw new Error("Impossible d'annuler le panier")
        }
    }

    public async payCaddy(token: string): Promise<void> {

        const res = await fetch(`${this.API_ENDPOINT}/purchase`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })

        if (!res.ok) {
            throw new Error("Paiement impossible")
        }
    }
}
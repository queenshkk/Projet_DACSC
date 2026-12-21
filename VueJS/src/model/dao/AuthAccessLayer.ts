import type { Client } from '../entity/Client'

export interface AuthAccessLayer {

    register(lastName: string, firstName: string): Promise<Client>

    login(lastName: string, firstName: string, clientNumber: number): Promise<string>

    logout(token: string): Promise<void>
}
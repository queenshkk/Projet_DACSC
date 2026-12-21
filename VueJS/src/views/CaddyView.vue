<script setup lang="ts">

import { ref, onMounted } from 'vue'

import type { CaddyItem } from '../model/entity/CaddyItem'
import type { Book } from '../model/entity/Book'

import type { CaddyAccessLayer } from '../model/dao/CaddyAccessLayer'
import type { BookAccessLayer } from '../model/dao/BookAccessLayer'

import { CaddyDAO_API } from '../model/dao/implementation/CaddyDAO_API'
import { BookDAO_API } from '../model/dao/implementation/BookDAO_API'

import { token } from '../model/AuthSession'

import CaddyTable from '../components/CaddyTable.vue'

const articles = ref<Array<CaddyItem>>([])
const books = ref<Array<Book>>([])
const message = ref('')

const caddyDAO: CaddyAccessLayer = new CaddyDAO_API()
const bookDAO: BookAccessLayer = new BookDAO_API()

async function loadCaddy() {

    articles.value = await caddyDAO.load(token.value)

    books.value = []

    for (const article of articles.value) {

        const book = await bookDAO.getById(article.bookId)

        books.value.push(book)
    }
}

onMounted(async () => {

    if (token.value) {

        try {
            await loadCaddy()
        }
        catch (error) {
            if (error instanceof Error) {
                message.value = error.message
            }
        }
    }
})

async function updateQuantity(bookId: number, quantity: number) {

    try {
        await caddyDAO.updateQuantity(token.value, bookId, quantity)

        await loadCaddy()

        message.value = "Quantité modifiée"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

async function deleteCaddy(bookId: number) {

    try {
        await caddyDAO.deleteCaddy(token.value, bookId)

        await loadCaddy()

        message.value = "Livre supprimé du panier"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

async function cleanCaddy() {

    try {
        await caddyDAO.cleanCaddy(token.value)

        await loadCaddy()

        message.value = "Panier annulé"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

async function payCaddy() {

    try {
        await caddyDAO.payCaddy(token.value)

        await loadCaddy()

        message.value = "Achat validé !"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

</script>

<template>

    <h2>Mon panier</h2>

    <p v-if="!token">
        Vous devez vous connecter pour consulter votre panier.
    </p>

    <div v-else>

        <CaddyTable
            :articles="articles"
            :books="books"
            @update-quantity="updateQuantity"
            @delete-book="deleteCaddy"
        />

        <div v-if="articles.length > 0">

            <button @click="cleanCaddy">
                Annuler le panier
            </button>

            <button @click="payCaddy">
                Valider l'achat
            </button>

        </div>

        <p>{{ message }}</p>

    </div>

</template>
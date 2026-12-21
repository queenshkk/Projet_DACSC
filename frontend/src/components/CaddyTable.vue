<script setup lang="ts">

import type { CaddyItem } from '../model/entity/CaddyItem'
import type { Book } from '../model/entity/Book'

const props = defineProps<{
    articles: Array<CaddyItem>
    books: Array<Book>
}>()

const emit = defineEmits<{
    (e: 'update-quantity', bookId: number, quantity: number): void
    (e: 'delete-book', bookId: number): void
}>()

function getTitle(bookId: number): string {

    for (const book of props.books) {
        if (book.id === bookId) {
            return book.title
        }
    }

    return ''
}

function getPrice(bookId: number): number {

    for (const book of props.books) {
        if (book.id === bookId) {
            return book.price
        }
    }

    return 0
}

function updateQuantity(bookId: number, event: Event) {

    const input = event.target as HTMLInputElement
    const quantity = Number(input.value)

    if (Number.isInteger(quantity) && quantity > 0) {
        emit('update-quantity', bookId, quantity)
    }
}

function getTotal(): number {

    let total = 0

    for (const article of props.articles) {
        total = total + getPrice(article.bookId) * article.quantity
    }

    return total
}

</script>

<template>

    <p v-if="props.articles.length === 0">
        Votre panier est vide.
    </p>

    <div v-else>

        <table>

            <thead>
                <tr>
                    <th>Livre</th>
                    <th>Prix unitaire</th>
                    <th>Quantité</th>
                    <th>Sous-total</th>
                    <th>Action</th>
                </tr>
            </thead>

            <tbody>

                <tr v-for="article in props.articles"
                    :key="article.id">

                    <td>{{ getTitle(article.bookId) }}</td>

                    <td>{{ getPrice(article.bookId) }} €</td>

                    <td>
                        <input type="number"
                               min="1"
                               :value="article.quantity"
                               @change="updateQuantity(article.bookId, $event)">
                    </td>

                    <td>
                        {{ (getPrice(article.bookId) * article.quantity).toFixed(2) }} €
                    </td>

                    <td>
                        <button @click="emit('delete-book', article.bookId)">
                            Supprimer
                        </button>
                    </td>

                </tr>

            </tbody>

        </table>

        <h3>Total : {{ getTotal().toFixed(2) }} €</h3>

    </div>

</template>
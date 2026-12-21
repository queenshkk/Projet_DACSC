<script setup lang="ts">

import { ref } from 'vue'
import type { Book } from '../model/entity/Book'
import type { Author } from '../model/entity/Author'
import type { Subject } from '../model/entity/Subject'

const props = defineProps<{
    books: Array<Book>
    authors: Array<Author>
    subjects: Array<Subject>
    connected: boolean
}>()

const emit = defineEmits<{
    (e: 'add-book', bookId: number, quantity: number): void
}>()

const quantity = ref<number>(1)

function getAuthorName(authorId: number): string {

    for (const author of props.authors) {
        if (author.id === authorId) {
            return author.lastName + ' ' + author.firstName
        }
    }

    return ''
}

function getSubjectName(subjectId: number): string {

    for (const subject of props.subjects) {
        if (subject.id === subjectId) {
            return subject.name
        }
    }

    return ''
}

function addBook(bookId: number) {

    if (quantity.value > 0) {
        emit('add-book', bookId, quantity.value)
    }
}

</script>

<template>

    <div v-if="props.connected">
        <label>Quantité : </label>
        <input type="number" v-model.number="quantity" min="1">
    </div>

    <p v-else>
        Connectez-vous pour ajouter des livres au panier.
    </p>

    <table>

        <thead>
            <tr>
                <th>ID</th>
                <th>Titre</th>
                <th>Auteur</th>
                <th>Sujet</th>
                <th>ISBN</th>
                <th>Pages</th>
                <th>Année</th>
                <th>Prix</th>
                <th>Stock</th>
                <th>Panier</th>
            </tr>
        </thead>

        <tbody>

            <tr v-for="book in props.books" :key="book.id">

                <td>{{ book.id }}</td>
                <td>{{ book.title }}</td>
                <td>{{ getAuthorName(book.authorId) }}</td>
                <td>{{ getSubjectName(book.subjectId) }}</td>
                <td>{{ book.isbn }}</td>
                <td>{{ book.pageCount }}</td>
                <td>{{ book.publishYear }}</td>
                <td>{{ book.price }} €</td>
                <td>{{ book.stockQuantity }}</td>

                <td>
                    <button
                        :disabled="!props.connected || book.stockQuantity <= 0"
                        @click="addBook(book.id)">
                        Ajouter
                    </button>
                </td>

            </tr>

        </tbody>

    </table>

</template>
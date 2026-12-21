<script setup lang="ts">

import { ref } from 'vue'
import type { Author } from '../model/entity/Author'
import type { Subject } from '../model/entity/Subject'
import type { BookSearchVM } from '../model/viewmodel/BookSearchVM'

const props = defineProps<{
    authors: Array<Author>
    subjects: Array<Subject>
}>()

const emit = defineEmits<{
    (e: 'search-books', criteres: BookSearchVM): void
}>()

const title = ref('')
const authorId = ref<number | null>(null)
const subjectId = ref<number | null>(null)
const maxPrice = ref<number | null>(null)

function search() {

    const criteres: BookSearchVM = {}

    if (title.value) {
        criteres.title = title.value
    }

    for (const author of props.authors) {
        if (author.id === authorId.value) {
            criteres.authorLastName = author.lastName
            criteres.authorFirstName = author.firstName
        }
    }

    for (const subject of props.subjects) {
        if (subject.id === subjectId.value) {
            criteres.subjectName = subject.name
        }
    }

    if (typeof maxPrice.value === 'number') {
        criteres.maxPrice = maxPrice.value
    }

    emit('search-books', criteres)
}

function reset() {

    title.value = ''
    authorId.value = null
    subjectId.value = null
    maxPrice.value = null

    search()
}

</script>

<template>

    <form @submit.prevent="search">

        <label>Titre : </label>
        <input v-model="title">

        <label>Auteur : </label>
        <select v-model="authorId">

            <option :value="null">Tous les auteurs</option>

            <option v-for="author in props.authors"
                    :key="author.id"
                    :value="author.id">
                {{ author.lastName }} {{ author.firstName }}
            </option>

        </select>

        <label>Sujet : </label>
        <select v-model="subjectId">

            <option :value="null">Tous les sujets</option>

            <option v-for="subject in props.subjects"
                    :key="subject.id"
                    :value="subject.id">
                {{ subject.name }}
            </option>

        </select>

        <label>Prix maximum : </label>
        <input type="number" v-model.number="maxPrice" min="0">

        <button type="submit">Rechercher</button>

        <button type="button" @click="reset">
            Réinitialiser
        </button>

    </form>

</template>
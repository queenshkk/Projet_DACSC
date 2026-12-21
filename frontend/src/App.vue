<script setup lang="ts">

import { ref } from 'vue'
import { RouterLink, RouterView } from 'vue-router'
import type { AuthAccessLayer } from './model/dao/AuthAccessLayer'
import { AuthDAO_API } from './model/dao/implementation/AuthDAO_API'
import { token, clearToken } from './model/AuthSession'

const dao: AuthAccessLayer = new AuthDAO_API()

const message = ref('')

async function logout() {
    try {
        await dao.logout(token.value)

        clearToken()

        message.value = "Déconnexion réussie !"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

</script>

<template>

    <h1>Librairie</h1>

    <nav>
        <RouterLink to="/register">Inscription</RouterLink>

        |

        <RouterLink to="/login">Connexion</RouterLink>

        |

        <RouterLink to="/books">Catalogue</RouterLink>

        |

        <RouterLink to="/cart">Mon panier</RouterLink>

        <button v-if="token" @click="logout">
            Déconnexion
        </button>
    </nav>

    <p v-if="token">Client connecté</p>
    <p v-else>Client non connecté</p>

    <p>{{ message }}</p>

    <hr>

    <RouterView />

</template>

<style>

body {
    margin: 0;
    font-family: Arial, sans-serif;
    background-color: #faf9f6;
    color: #333333;
}

#app {
    max-width: 1300px;
    margin: auto;
    padding: 30px;
}

h1 {
    font-family: Georgia, serif;
    font-size: 36px;
    color: #536653;
    font-weight: normal;
}

h2 {
    font-family: Georgia, serif;
    color: #536653;
    font-weight: normal;
}

nav {
    background-color: #e8ede5;
    padding: 15px;
    border-radius: 8px;
}

nav a {
    text-decoration: none;
    color: #536653;
    margin: 0 12px;
}

nav a:hover {
    text-decoration: underline;
}

nav .router-link-active {
    font-weight: bold;
}

form {
    background-color: white;
    padding: 20px;
    border: 1px solid #e3e1dc;
    border-radius: 8px;
    margin-bottom: 20px;
}

form div {
    margin-bottom: 15px;
}

input,
select {
    padding: 10px;
    margin: 5px;
    border: 1px solid #d5d9d2;
    border-radius: 5px;
    background-color: #ffffff;
}

input[type="number"] {
    width: 90px;
}

button {
    background-color: #627963;
    color: white;
    border: none;
    border-radius: 5px;
    padding: 10px 15px;
    margin: 5px;
    cursor: pointer;
}

button:hover {
    background-color: #4d624e;
}

button:disabled {
    background-color: #c5c9c3;
    cursor: not-allowed;
}

table {
    width: 100%;
    border-collapse: collapse;
    background-color: white;
    margin-top: 20px;
}

th {
    background-color: #e8ede5;
    color: #536653;
    padding: 12px;
}

td {
    padding: 12px;
    border-bottom: 1px solid #e3e1dc;
}

tbody tr:hover {
    background-color: #f5f5f0;
}

hr {
    border: none;
    border-top: 1px solid #e3e1dc;
    margin: 25px 0;
}

</style>
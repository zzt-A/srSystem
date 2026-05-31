import {createRouter, createWebHistory} from 'vue-router'
import Home from "../view/home.vue"
import Login from "../view/login.vue"
import Welcome from "../view/home/welcome.vue";
import Help from "../view/home/help.vue";
import Filetrans from "../view/home/filetrans.vue";

const routes = [{
    path: "/",
    redirect: "/home/filetrans"
},
{
    path: "/home",
    component: Home,
    children: [
        {
            path: "welcome",
            component: Welcome
        },
        {
            path: "help",
            component: Help
        },
        {
            path: "filetrans",
            component: Filetrans
        },
        {
            path: "member",
            component: () => import('../view/home/member.vue')
        },
        {
            path: "order",
            component: () => import('../view/home/order.vue')
        }
    ]
},
    {
        path: "/login",
        component: Login
    },
]
const router = createRouter({
    history: createWebHistory(),
    routes
})
export default router
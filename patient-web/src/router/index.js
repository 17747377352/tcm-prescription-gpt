import { createRouter, createWebHistory } from 'vue-router'
import IntakeSubmitView from '../views/IntakeSubmitView.vue'
import IntakeResultView from '../views/IntakeResultView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'intake-submit',
      component: IntakeSubmitView,
    },
    {
      path: '/result/:token',
      name: 'intake-result',
      component: IntakeResultView,
      props: true,
    },
  ],
})

export default router

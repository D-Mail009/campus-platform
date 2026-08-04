import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/LoginView.vue'),
        meta: { guest: true }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/RegisterView.vue'),
        meta: { guest: true }
    },
    {
        path: '/',
        name: 'Home',
        component: () => import('../views/HomeView.vue')
    },
    {
        path: '/posts/:id',
        name: 'PostDetail',
        component: () => import('../views/PostDetailView.vue')
    },
    {
        path: '/publish',
        name: 'Publish',
        component: () => import('../views/PublishView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/profile',
        name: 'Profile',
        component: () => import('../views/ProfileView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-posts',
        name: 'MyPosts',
        component: () => import('../views/MyPostsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-comments',
        name: 'MyComments',
        component: () => import('../views/MyCommentsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-notifications',
        name: 'MyNotifications',
        component: () => import('../views/MyNotificationsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-contacts',
        name: 'MyContacts',
        component: () => import('../views/MyContactsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-favorites',
        name: 'MyFavorites',
        component: () => import('../views/MyFavoritesView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/second-hand',
        name: 'SecondHand',
        component: () => import('../views/SecondHandView.vue')
    },
    {
        path: '/second-hand/:id',
        name: 'SecondHandDetail',
        component: () => import('../views/SecondHandDetailView.vue')
    },
    {
        path: '/second-hand/publish',
        name: 'PublishSecondHand',
        component: () => import('../views/PublishSecondHandView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/activity',
        name: 'Activity',
        component: () => import('../views/ActivityView.vue')
    },
    {
        path: '/activity/:id',
        name: 'ActivityDetail',
        component: () => import('../views/ActivityDetailView.vue')
    },
    {
        path: '/activity/create',
        name: 'CreateActivity',
        component: () => import('../views/CreateActivityView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/forum',
        name: 'Forum',
        component: () => import('../views/ForumView.vue')
    },
    {
        path: '/forum/section/:sectionId',
        name: 'ForumSection',
        component: () => import('../views/ForumSectionView.vue')
    },
    {
        path: '/forum/post/:id',
        name: 'ForumPostDetail',
        component: () => import('../views/ForumPostDetailView.vue')
    },
    {
        path: '/forum/post/create',
        name: 'CreateForumPost',
        component: () => import('../views/CreateForumPostView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/recognition',
        name: 'Recognition',
        component: () => import('../views/RecognitionView.vue')
    },
    {
        path: '/hotspot',
        name: 'Hotspot',
        component: () => import('../views/HotspotView.vue')
    },
    {
        path: '/admin',
        name: 'Admin',
        component: () => import('../views/admin/AdminLayout.vue'),
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('../views/admin/DashboardView.vue')
            },
            {
                path: '',
                redirect: '/admin/dashboard'
            },
            {
                path: 'pending',
                name: 'PendingReview',
                component: () => import('../views/admin/PendingReviewView.vue')
            },
            {
                path: 'users',
                name: 'UserManagement',
                component: () => import('../views/admin/UserManagementView.vue')
            },
            {
                path: 'announcements',
                name: 'Announcements',
                component: () => import('../views/admin/AnnouncementView.vue')
            },
            {
                path: 'all-posts',
                name: 'AllPosts',
                component: () => import('../views/admin/AllPostsView.vue')
            },
            {
                path: 'comments',
                name: 'CommentManagement',
                component: () => import('../views/admin/CommentManagementView.vue')
            },
            {
                path: 'matching',
                name: 'Matching',
                component: () => import('../views/admin/MatchingView.vue')
            },
            {
                path: 'categories',
                name: 'CategoryStats',
                component: () => import('../views/admin/CategoryStatsView.vue')
            },

            {
                path: 'second-hand-review',
                name: 'SecondHandReview',
                component: () => import('../views/admin/SecondHandReviewView.vue')
            },
            {
                path: 'activity',
                name: 'ActivityManagement',
                component: () => import('../views/admin/ActivityManagementView.vue')
            },
            {
                path: 'post-review',
                name: 'PostReview',
                component: () => import('../views/admin/PostReviewView.vue')
            },
            {
                path: 'credit-appeal',
                name: 'CreditAppealAdmin',
                component: () => import('../views/admin/CreditAppealAdmin.vue')
            }
        ]
    },
    {
        path: '/credit-appeal',
        name: 'CreditAppeal',
        component: () => import('../views/CreditAppealList.vue'),
        meta: { requiresAuth: true }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// Navigation guard
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    const userStr = localStorage.getItem('user')
    const user = userStr ? JSON.parse(userStr) : null

    console.log('=== Router Guard ===')
    console.log('To:', to.path)
    console.log('Token exists:', !!token)
    console.log('User exists:', !!user)
    console.log('User data:', user)

    // Redirect logged-in users away from guest-only pages
    if (to.meta.guest && token) {
        console.log('Guest route, redirecting to home')
        return next('/')
    }

    // Check authentication for protected routes
    if (to.meta.requiresAuth && !token) {
        console.log('Auth required, redirecting to login')
        return next('/login')
    }

    // Check admin role for admin routes
    if (to.meta.requiresAdmin) {
        console.log('Admin route, checking role...')
        console.log('User role:', user?.role)
        console.log('Role check:', user?.role === 'ADMIN')
        if (!user || user.role !== 'ADMIN') {
            console.log('Admin access denied!')
            return next('/')
        }
        console.log('Admin access granted!')
    }

    next()
})

export default router

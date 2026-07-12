package com.krishifarms.mobile.feature.admin.navigation

object AdminRoutes {
    const val HUB = "admin"
    const val CATALOG_LIST = "admin/catalog/{catalogType}"
    const val CATALOG_FORM = "admin/catalog/{catalogType}/form"
    const val CATALOG_FORM_EDIT = "admin/catalog/{catalogType}/form/{itemId}"
    const val USERS = "admin/users"
    const val USER_FORM = "admin/users/form"
    const val USER_FORM_EDIT = "admin/users/form/{userId}"

    const val ARG_CATALOG_TYPE = "catalogType"
    const val ARG_ITEM_ID = "itemId"
    const val ARG_USER_ID = "userId"

    fun catalogList(catalogType: String) = "admin/catalog/$catalogType"
    fun catalogForm(catalogType: String) = "admin/catalog/$catalogType/form"
    fun catalogFormEdit(catalogType: String, itemId: String) = "admin/catalog/$catalogType/form/$itemId"
    fun userFormEdit(userId: String) = "admin/users/form/$userId"
}

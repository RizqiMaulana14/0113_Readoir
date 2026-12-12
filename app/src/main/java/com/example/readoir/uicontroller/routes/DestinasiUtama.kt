package com.example.readoir.uicontroller.routes

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val title = "Readoir"
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Masuk"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val title = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val title = "Beranda"
}

object DestinasiLibrary : DestinasiNavigasi {
    override val route = "library"
    override val title = "Perpustakaan"
}

object DestinasiDetailBuku : DestinasiNavigasi {
    override val route = "book_detail"
    override val title = "Detail Buku"
    const val bookIdArg = "bookId"
    val routeWithArgs = "$route/{$bookIdArg}"
}

object DestinasiTambahBuku : DestinasiNavigasi {
    override val route = "book_add"
    override val title = "Tambah Buku"
}

object DestinasiEditBuku : DestinasiNavigasi {
    override val route = "book_edit"
    override val title = "Edit Buku"
    const val bookIdArg = "bookId"
    val routeWithArgs = "$route/{$bookIdArg}"
}

object DestinasiKategori : DestinasiNavigasi {
    override val route = "categories"
    override val title = "Manajemen Kategori"
}

object DestinasiDetailKategori : DestinasiNavigasi {
    override val route = "category_detail"
    override val title = "Detail Kategori"
    const val categoryIdArg = "categoryId"
    val routeWithArgs = "$route/{$categoryIdArg}"
}

object DestinasiTracker : DestinasiNavigasi {
    override val route = "tracker"
    override val title = "Pelacak"
}

object DestinasiJournal : DestinasiNavigasi {
    override val route = "journal"
    override val title = "Jurnal"
}

object DestinasiProfile : DestinasiNavigasi {
    override val route = "profile"
    override val title = "Profil"
}

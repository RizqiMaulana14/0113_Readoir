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

object DestinasiDetailTracker : DestinasiNavigasi {
    override val route = "tracker_detail"
    override val title = "Detail Aktivitas Membaca"
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$sessionIdArg}"
}

object DestinasiTambahTracker : DestinasiNavigasi {
    override val route = "tracker_add"
    override val title = "Tambah Aktivitas Membaca"
}

object DestinasiEditTracker : DestinasiNavigasi {
    override val route = "tracker_edit"
    override val title = "Edit Aktivitas Membaca"
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$sessionIdArg}"
}

object DestinasiReview : DestinasiNavigasi {
    override val route = "reviews"
    override val title = "Rating & Ulasan"
}

object DestinasiDetailReview : DestinasiNavigasi {
    override val route = "review_detail"
    override val title = "Detail Rating & Ulasan"
    const val reviewIdArg = "reviewId"
    val routeWithArgs = "$route/{$reviewIdArg}"
}

object DestinasiTambahReview : DestinasiNavigasi {
    override val route = "review_add"
    override val title = "Tambah Rating & Ulasan"
    const val bookIdArg = "bookId"
    val routeWithOptionalBook = "$route?$bookIdArg={$bookIdArg}"
}

object DestinasiEditReview : DestinasiNavigasi {
    override val route = "review_edit"
    override val title = "Edit Rating & Ulasan"
    const val reviewIdArg = "reviewId"
    val routeWithArgs = "$route/{$reviewIdArg}"
}

object DestinasiJournal : DestinasiNavigasi {
    override val route = "journal"
    override val title = "Jurnal"
}

object DestinasiDetailJournal : DestinasiNavigasi {
    override val route = "journal_detail"
    override val title = "Detail Jurnal Membaca"
    const val journalIdArg = "journalId"
    val routeWithArgs = "$route/{$journalIdArg}"
}

object DestinasiTambahJournal : DestinasiNavigasi {
    override val route = "journal_add"
    override val title = "Tambah Jurnal Membaca"
}

object DestinasiEditJournal : DestinasiNavigasi {
    override val route = "journal_edit"
    override val title = "Edit Jurnal Membaca"
    const val journalIdArg = "journalId"
    val routeWithArgs = "$route/{$journalIdArg}"
}

object DestinasiStatistik : DestinasiNavigasi {
    override val route = "statistics"
    override val title = "Statistik Membaca"
}

object DestinasiProfile : DestinasiNavigasi {
    override val route = "profile"
    override val title = "Profil"
}

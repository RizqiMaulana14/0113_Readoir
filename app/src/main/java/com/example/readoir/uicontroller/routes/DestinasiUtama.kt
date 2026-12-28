package com.example.readoir.uicontroller.routes

import com.example.readoir.R

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val titleRes = R.string.app_name
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.title_login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.title_daftar_akun
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = R.string.nav_beranda
}

object DestinasiLibrary : DestinasiNavigasi {
    override val route = "library"
    override val titleRes = R.string.nav_perpustakaan
}

object DestinasiDetailBuku : DestinasiNavigasi {
    override val route = "book_detail"
    override val titleRes = R.string.title_detail_buku
    const val bookIdArg = "bookId"
    val routeWithArgs = "$route/{$bookIdArg}"
}

object DestinasiTambahBuku : DestinasiNavigasi {
    override val route = "book_add"
    override val titleRes = R.string.title_tambah_buku
}

object DestinasiEditBuku : DestinasiNavigasi {
    override val route = "book_edit"
    override val titleRes = R.string.title_edit_buku
    const val bookIdArg = "bookId"
    val routeWithArgs = "$route/{$bookIdArg}"
}

object DestinasiKategori : DestinasiNavigasi {
    override val route = "categories"
    override val titleRes = R.string.title_kategori
}

object DestinasiDetailKategori : DestinasiNavigasi {
    override val route = "category_detail"
    override val titleRes = R.string.title_detail_kategori
    const val categoryIdArg = "categoryId"
    val routeWithArgs = "$route/{$categoryIdArg}"
}

object DestinasiTracker : DestinasiNavigasi {
    override val route = "tracker"
    override val titleRes = R.string.nav_pelacak
}

object DestinasiDetailTracker : DestinasiNavigasi {
    override val route = "tracker_detail"
    override val titleRes = R.string.title_detail_tracker
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$sessionIdArg}"
}

object DestinasiTambahTracker : DestinasiNavigasi {
    override val route = "tracker_add"
    override val titleRes = R.string.title_tambah_tracker
}

object DestinasiEditTracker : DestinasiNavigasi {
    override val route = "tracker_edit"
    override val titleRes = R.string.title_edit_tracker
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$sessionIdArg}"
}

object DestinasiReview : DestinasiNavigasi {
    override val route = "reviews"
    override val titleRes = R.string.title_review
}

object DestinasiDetailReview : DestinasiNavigasi {
    override val route = "review_detail"
    override val titleRes = R.string.title_detail_review
    const val reviewIdArg = "reviewId"
    val routeWithArgs = "$route/{$reviewIdArg}"
}

object DestinasiTambahReview : DestinasiNavigasi {
    override val route = "review_add"
    override val titleRes = R.string.title_tambah_review
    const val bookIdArg = "bookId"
    val routeWithOptionalBook = "$route?$bookIdArg={$bookIdArg}"
}

object DestinasiEditReview : DestinasiNavigasi {
    override val route = "review_edit"
    override val titleRes = R.string.title_edit_review
    const val reviewIdArg = "reviewId"
    val routeWithArgs = "$route/{$reviewIdArg}"
}

object DestinasiJournal : DestinasiNavigasi {
    override val route = "journal"
    override val titleRes = R.string.nav_jurnal
}

object DestinasiDetailJournal : DestinasiNavigasi {
    override val route = "journal_detail"
    override val titleRes = R.string.title_detail_journal
    const val journalIdArg = "journalId"
    val routeWithArgs = "$route/{$journalIdArg}"
}

object DestinasiTambahJournal : DestinasiNavigasi {
    override val route = "journal_add"
    override val titleRes = R.string.title_tambah_journal
}

object DestinasiEditJournal : DestinasiNavigasi {
    override val route = "journal_edit"
    override val titleRes = R.string.title_edit_journal
    const val journalIdArg = "journalId"
    val routeWithArgs = "$route/{$journalIdArg}"
}

object DestinasiStatistik : DestinasiNavigasi {
    override val route = "statistics"
    override val titleRes = R.string.title_statistik
}

object DestinasiProfile : DestinasiNavigasi {
    override val route = "profile"
    override val titleRes = R.string.nav_profil
}

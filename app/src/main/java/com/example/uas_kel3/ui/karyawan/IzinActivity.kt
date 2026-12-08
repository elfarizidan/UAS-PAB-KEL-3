package com.example.uas_kel3.ui.karyawan

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Pengajuan
import com.example.uas_kel3.data.repository.IzinRepository
import com.example.uas_kel3.databinding.ActivityListBinding
import com.example.uas_kel3.databinding.ItemIzinBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.setupFilter
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.visible

class IzinViewModel : BaseViewModel() {
    private val repo = IzinRepository()
    private val _list = MutableLiveData<Resource<List<Pengajuan>>>()
    val list: LiveData<Resource<List<Pengajuan>>> = _list
    var status: String? = "menunggu"

    fun load() = _list.load { repo.list(status) }
    fun approve(id: Int) = act({ repo.approve(id) }) { load() }
    fun reject(id: Int) = act({ repo.reject(id) }) { load() }
}

/** Owner menyetujui / menolak pengajuan izin dan sakit. */
class IzinActivity : BaseActivity<ActivityListBinding>(ActivityListBinding::inflate) {
    private val vm: IzinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Pengajuan Izin/Sakit")
        val state = StateHelper(binding.state, binding.recycler)
        binding.chipScroll.visible(true)
        binding.chips.setupFilter(
            listOf("Menunggu" to "menunggu", "Disetujui" to "disetujui", "Ditolak" to "ditolak", "Semua" to null),
            vm.status,
        ) { vm.status = it; vm.load() }

        val adapter = SimpleAdapter<Pengajuan, ItemIzinBinding>(ItemIzinBinding::inflate, { a, b -> a.id == b.id }) { p ->
            val j = p.jadwal
            tvTitle.text = "${j?.user?.name ?: "-"} · ${Format.capitalize(p.jenis)}"
            tvSub.text = "${Format.tanggal(j?.tanggal)}  ·  ${j?.shift?.nama ?: "-"} ${j?.shift?.jam.orEmpty()}"
            tvBody.text = p.alasan
            tvStatus.text = statusLabel(p.status)
            tvStatus.setTextColor(root.context.statusColor(p.status))
            tvExtra.visible(p.pemutus != null)
            tvExtra.text = "Diputuskan oleh ${p.pemutus?.name}"
            actions.visible(p.status == "menunggu")
            btnNegative.text = "Tolak"
            btnPositive.text = "Setujui"
            btnNegative.setOnClickListener { confirm("Tolak pengajuan?", p.alasan, "Tolak") { vm.reject(p.id) } }
            btnPositive.setOnClickListener {
                confirm("Setujui ${p.jenis}?", "Jadwal jadi ${p.jenis} dan shift ini tidak digaji.", "Setujui") { vm.approve(p.id) }
            }
        }
        binding.recycler.adapter = adapter
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(this, ::toast)
        vm.list.observe(this) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, "Tidak ada pengajuan")
                }
            }
        }
        if (vm.list.value == null) vm.load()
    }
}

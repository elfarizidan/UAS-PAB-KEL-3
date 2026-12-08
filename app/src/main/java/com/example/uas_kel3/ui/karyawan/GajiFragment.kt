package com.example.uas_kel3.ui.karyawan

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Gaji
import com.example.uas_kel3.data.repository.GajiRepository
import com.example.uas_kel3.databinding.FragmentGajiBinding
import com.example.uas_kel3.databinding.ItemIzinBinding
import com.example.uas_kel3.ui.common.BaseFragment
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.visible

class GajiSayaViewModel : BaseViewModel() {
    private val repo = GajiRepository()
    private val _list = MutableLiveData<Resource<List<Gaji>>>()
    val list: LiveData<Resource<List<Gaji>>> = _list

    fun load() = _list.load { repo.mine() }
}

/** Tab Gaji karyawan: gaji harian, bonus, status bayar. */
class GajiFragment : BaseFragment<FragmentGajiBinding>(FragmentGajiBinding::inflate) {
    private val vm: GajiSayaViewModel by viewModels()
    private var started = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        val state = StateHelper(b.state, b.recycler)
        val adapter = SimpleAdapter<Gaji, ItemIzinBinding>(ItemIzinBinding::inflate, { x, y -> x.id == y.id }) { g ->
            tvTitle.text = Format.tanggal(g.tanggal)
            tvSub.text = Format.rupiah(g.total)
            tvBody.text = g.rincian()
            tvStatus.text = statusLabel(g.status)
            tvStatus.setTextColor(root.context.statusColor(g.status))
            tvExtra.visible(g.isDibayar)
            tvExtra.text = "Dibayar ${Format.tanggalPendek(g.dibayarPada)}"
            actions.visible(false)
        }
        b.recycler.adapter = adapter
        b.swipe.setColorSchemeResources(R.color.primary)
        b.swipe.setOnRefreshListener { vm.load() }

        vm.list.observe(viewLifecycleOwner) { res ->
            b.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (adapter.itemCount == 0) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, "Belum ada gaji. Gaji tercatat otomatis setiap check-in.")
                    b.tvBelum.text = Format.rupiah(res.data.filter { !it.isDibayar }.sumOf { it.total })
                    b.tvSudah.text = Format.rupiah(res.data.filter { it.isDibayar }.sumOf { it.total })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isHidden) vm.load()
        started = true
    }

    override fun refresh() {
        if (started) vm.load()
    }
}

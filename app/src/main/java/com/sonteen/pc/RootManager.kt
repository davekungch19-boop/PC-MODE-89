package com.sonteen.pc

import java.io.DataOutputStream

object RootManager {
    fun isRooted(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su -c id")
            val output = process.inputStream.bufferedReader().readText()
            output.contains("uid=0")
        } catch (e: Exception) {
            false
        }
    }

    fun executeRootCommand(commands: List<String>): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            for (cmd in commands) {
                os.writeBytes("$cmd\n")
            }
            os.writeBytes("exit\n")
            os.flush()
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }

    fun applyEmulatorSpoof(): Boolean {
        val props = listOf(
            "resetprop ro.product.cpu.abi x86_64",
            "resetprop ro.product.cpu.abilist x86_64,x86,arm64-v8a,armeabi-v7a,armeabi",
            "resetprop ro.product.cpu.abilist32 x86,armeabi-v7a,armeabi",
            "resetprop ro.product.cpu.abilist64 x86_64,arm64-v8a",
            "resetprop ro.dalvik.vm.isa.arm x86",
            "resetprop ro.dalvik.vm.isa.arm64 x86_64",
            "resetprop ro.kernel.qemu 1",
            "resetprop ro.boot.qemu 1",
            "resetprop ro.boot.hypervisor 1",
            "resetprop hypervisor.type kvm",
            "resetprop ro.product.manufacturer Google",
            "resetprop ro.product.brand google",
            "resetprop ro.product.model sdk_gphone64_x86_64",
            "resetprop ro.product.name sdk_gphone64_x86_64",
            "resetprop ro.product.device emulator64_x86_64",
            "resetprop ro.product.board goldfish_x86_64",
            "resetprop ro.product.hardware ranchu",
            "resetprop ro.hardware ranchu",
            "resetprop ro.boot.hardware ranchu",
            "resetprop ro.build.characteristics nosdcard,emulator",
            "resetprop ro.build.product sdk_gphone64_x86_64"
        )
        return executeRootCommand(props)
    }

    fun checkSpoofStatus(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("getprop ro.product.model")
            val output = process.inputStream.bufferedReader().readText().trim()
            output == "sdk_gphone64_x86_64"
        } catch (e: Exception) {
            false
        }
    }
}

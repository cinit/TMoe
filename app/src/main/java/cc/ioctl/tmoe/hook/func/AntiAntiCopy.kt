package cc.ioctl.tmoe.hook.func

import android.app.AndroidAppHelper
import android.widget.Toast
import cc.ioctl.tmoe.R
import cc.ioctl.tmoe.base.annotation.FunctionHookEntry
import cc.ioctl.tmoe.hook.base.CommonDynamicHook
import cc.ioctl.tmoe.ui.LocaleController
import cc.ioctl.tmoe.util.deobf.TgDeobf
import com.github.kyuubiran.ezxhelper.utils.*

@FunctionHookEntry
object AntiAntiCopy : CommonDynamicHook() {
    private var isOF=true
    var isNoForw=false

    override fun initOnce(): Boolean = tryOrLogFalse {

        if ( AntiAntiForward.isEnabledByUser){
            AntiAntiForward.isEnabledByUser=false
        }


        // obfuscated builds: isChatNoForwards(TLRPC.Chat) and isPeerNoForwards(long)
        // are renamed separately, hook every variant we know about
        findAllMethods("org.telegram.messenger.MessagesController") {
            name == TgDeobf.mn("org.telegram.messenger.MessagesController", "isChatNoForwards")
                    || name == TgDeobf.mn("org.telegram.messenger.MessagesController", "isPeerNoForwards")
        }.hookAfter {
            if (isEnabled) {
                isNoForw=it.result as Boolean
                if(isOF) it.result = false
            }
        }

        // processSelectedOption / openForward are not mapped for obfuscated builds
        // (renamed with sparse-switch dispatch); these hooks are skipped there and
        // the copy restriction is still lifted by the isChatNoForwards hooks above.
        if (!TgDeobf.isObfuscated()) {
            findMethod("org.telegram.ui.ChatActivity") { name == "processSelectedOption" }.hookBefore {
                if (!isEnabled) return@hookBefore

                if (it.args[0] == 2) {
                    if (isNoForw) {
                        it.result = null
                        Toast.makeText(
                            AndroidAppHelper.currentApplication().applicationContext,
                            LocaleController.getString("ForwardsRestrictedInfoGroup", R.string.ForwardsRestrictedInfoGroup),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            }

            findMethod("org.telegram.ui.ChatActivity"){ name=="openForward" }.hookMethod {
                before { isOF=false }
                after { isOF=true }
            }
        }

    }
}

package org.github.erikzielke.gotoproject

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.Toggleable
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.openapi.wm.WindowManager
import com.intellij.util.BitUtil.isSet
import com.intellij.util.BitUtil.set
import java.awt.Frame
import java.awt.event.KeyEvent

internal class GoToProjectWindowAction(
    var project: Project,
) : AnAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    init {
        templatePresentation.setText(project.name, false)
    }

    override fun update(e: AnActionEvent) {
        Toggleable.setSelected(e.presentation, e.getData(CommonDataKeys.PROJECT) == project)
    }

    override fun actionPerformed(e: AnActionEvent) {
        val projectFrame = WindowManager.getInstance().getFrame(project) ?: return
        val frameState = projectFrame.extendedState
        if (SystemInfoRt.isMac && isSet(projectFrame.extendedState, Frame.ICONIFIED) && e.inputEvent is KeyEvent) {
            // On Mac minimized window should not be restored this way
            return
        }

        if (isSet(frameState, Frame.ICONIFIED)) {
            // restore the frame if it is minimized
            projectFrame.setExtendedState(set(frameState, Frame.ICONIFIED, false))
        }

        projectFrame.toFront()
    }
}

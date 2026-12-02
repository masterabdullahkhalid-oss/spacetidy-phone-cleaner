package com.kmtech.spacetidy.common.files.core.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * On-device coverage for [createSymlink] (uses android.system.Os, so it cannot run on the JVM).
 *
 * Regression guard: createSymlink used to confirm success with File.exists(), which FOLLOWS the link
 * and so wrongly reported a dangling symlink (target not yet created) as a failure. It now verifies
 * with isSymbolicLink() (NOFOLLOW).
 */
@RunWith(AndroidJUnit4::class)
class FileExtensionsSymlinkTest {

    private val workDir: File = File(
        InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
        "symlink-test-${System.nanoTime()}",
    ).apply { mkdirs() }

    @After
    fun tearDown() {
        workDir.deleteRecursively()
    }

    @Test
    fun createSymlink_toExistingTarget_reportsSuccess() {
        val target = File(workDir, "target.txt").apply { writeText("hi") }
        val link = File(workDir, "link_existing")

        assertTrue("creation should succeed", link.createSymlink(target))
        assertTrue("node should be a symlink", link.isSymbolicLink())
        assertTrue("link resolves to an existing target", link.exists())
    }

    @Test
    fun createSymlink_toMissingTarget_dangling_reportsSuccess() {
        val target = File(workDir, "does_not_exist")
        val link = File(workDir, "link_dangling")
        assertFalse("precondition: target is missing", target.exists())

        // The fix: a dangling symlink is still a successful creation.
        assertTrue("dangling symlink creation should report success", link.createSymlink(target))
        assertTrue("node should be a symlink (NOFOLLOW)", link.isSymbolicLink())
        assertFalse("exists() follows the dangling link, so it is false", link.exists())
    }
}

package com.example.getfit.view

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.getfit.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GetFitE2ETest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun testFlowCreationProfilEtNavigation() {
        // Attendre que le Splash disparaisse (2s + marge)
        Thread.sleep(3000)

        // On vérifie qu'on est sur l'accueil
        onView(withId(R.id.tvWelcome)).check(matches(isDisplayed()))

        // Si le bouton Créer Profil est visible, on le clique (cas première install)
        onView(withId(R.id.btnCreerProfil)).perform(click())

        // On remplit le formulaire de profil
        onView(withId(R.id.textInputUsername)).perform(typeText("Doha Test"), closeSoftKeyboard())
        
        // On clique sur sauvegarder
        onView(withId(R.id.btnSauvegarder)).perform(click())

        // On vérifie le dialogue de succès (en attendant un peu)
        Thread.sleep(1000)
        onView(withText("Succès")).check(matches(isDisplayed()))
        
        // On revient à l'accueil via le bouton du dialogue
        onView(withText("Retour à l'accueil")).perform(click())

        // On vérifie que les boutons principaux sont maintenant visibles
        onView(withId(R.id.btnMesProgrammes)).check(matches(isDisplayed()))
    }
}

# Analyse de Qualité d'Eau par Caméra Mobile

## 📋 Vue d'ensemble

Cette fonctionnalité permet d'évaluer qualitativement la qualité de l'eau en utilisant uniquement la caméra du smartphone Android. L'application analyse visuellement l'eau et la classe en 3 niveaux : **Bonne**, **Moyenne**, ou **Mauvaise**, avec un pourcentage de confiance et des conseils personnalisés.

⚠️ **IMPORTANT** : Cette estimation est basée uniquement sur l'analyse visuelle. Elle ne remplace **PAS** une analyse de laboratoire professionnelle. Les contaminants chimiques et pathogènes invisibles ne peuvent pas être détectés par cette méthode.

## 🔧 Compatibilité 16 KB (Android 15+)

L'application est **100% compatible** avec les appareils utilisant une taille de page mémoire de 16 KB (requis pour Android 15+ et Google Play à partir de novembre 2025).

✅ **Aucune bibliothèque native** : L'application n'utilise que du code Java/Kotlin pur, sans fichiers `.so` (bibliothèques natives). Cela garantit une compatibilité automatique avec les appareils 16 KB.

- ✅ Pas de TensorFlow Lite
- ✅ Pas d'OpenCV
- ✅ Pas de bibliothèques natives
- ✅ 100% compatible 16 KB

## 🎯 Fonctionnalités

- **Capture d'images** : Prendre jusqu'à 3 photos pour améliorer la précision
- **Analyse heuristique** : Mesures de turbidité, couleur, opacité et densité de particules
- **Classification automatique** : 3 niveaux de qualité avec score de confiance
- **Histogramme couleur** : Visualisation des canaux RGB
- **Conseils personnalisés** : Recommandations basées sur les résultats
- **Calibration** : Ajustement avec une image de référence
- **Traitement local** : Toutes les analyses sont effectuées sur l'appareil (privacy)
- **100% Heuristique** : Analyse basée uniquement sur des algorithmes d'image processing (pas de ML)

## 🏗️ Architecture

### Composants principaux

1. **`ImageProcessor.kt`** : Prétraitement et mesures heuristiques
   - Extraction ROI (région d'intérêt)
   - Correction balance des blancs
   - Flou gaussien
   - Conversion LAB/HSV
   - Estimation turbidité, couleur, opacité

2. **`WaterQualityAnalyzer.kt`** : Orchestration de l'analyse
   - Classification qualité
   - Calcul confiance
   - Génération conseils
   - Calibration

3. **`WaterQualityActivity.kt`** : Interface utilisateur
   - Capture CameraX
   - Affichage résultats
   - Visualisation histogramme

## 📱 Utilisation

### Interface utilisateur

1. **Ouvrir l'activité** : `WaterQualityActivity`
2. **Prendre des photos** : Cliquer sur "Prendre photo" (jusqu'à 3)
3. **Analyser** : Cliquer sur "Analyser" pour obtenir les résultats
4. **Calibrer** (optionnel) : Utiliser "Calibrer" avec une carte blanche ou verre d'eau claire

### Résultat JSON

Le résultat est retourné au format JSON :

```json
{
  "quality": "Bonne|Moyenne|Mauvaise",
  "confidence": 85,
  "turbidity_est": 15.5,
  "hue_shift": 10.2,
  "opacity_est": 8.3,
  "particle_density": 12.1,
  "advice": "Conseil personnalisé..."
}
```

## 🔧 Calibration

### Pourquoi calibrer ?

La calibration permet d'ajuster les seuils de détection selon :
- Les conditions d'éclairage
- Les caractéristiques de la caméra
- L'environnement de capture

### Comment calibrer ?

1. Placez une **carte blanche** ou un **verre d'eau claire** devant la caméra
2. Cliquez sur le bouton **"Calibrer"**
3. Capturez l'image de référence
4. Les valeurs de référence sont stockées et utilisées pour ajuster les mesures futures

### Calibration manuelle (code)

```kotlin
val analyzer = WaterQualityAnalyzer()
val referenceBitmap = // ... charger image de référence
analyzer.calibrateWithReference(referenceBitmap)
```

## 📊 Analyse Heuristique

L'application utilise uniquement des algorithmes d'analyse d'image heuristiques (sans Machine Learning) :

- **Turbidité** : Variance de luminosité locale
- **Couleur** : Détection de décalage de teinte (hue shift)
- **Opacité** : Valeur V moyenne (HSV)
- **Particules** : Détection de contours et variations de contraste

Ces mesures sont combinées pour classifier l'eau en 3 niveaux avec un score de confiance.

## 🧪 Tests

### Tests unitaires

Exécuter les tests :

```bash
./gradlew test
```

### Tests d'intégration

1. **Conditions de test** :
   - Éclairage : Lumière naturelle ou artificielle uniforme
   - Fond : Blanc ou gris neutre
   - Conteneur : Verre transparent, bouteille claire

2. **Jeu d'images de test** :
   - Eau claire (distillée)
   - Eau légèrement trouble (avec particules)
   - Eau colorée (thé, café dilué)

3. **Erreurs connues** :
   - **Reflets** : Peuvent fausser la détection de couleur
   - **Éclairage variable** : Affecte la balance des blancs
   - **Fond coloré** : Peut influencer la détection de teinte
   - **Profondeur** : Eau très profonde peut paraître plus opaque

## 📊 Mesures heuristiques

### Turbidité

- **Méthode** : Variance locale de luminosité
- **Plage** : 0-100 (0 = claire, 100 = très trouble)
- **Seuils** :
  - < 25 : Bonne
  - 25-50 : Moyenne
  - > 50 : Mauvaise

### Décalage de teinte (Hue Shift)

- **Méthode** : Comparaison avec teinte de référence (bleu-cyan)
- **Détection** : Teintes jaunâtres/verdâtres (sels, algues)
- **Plage** : 0-100 degrés

### Opacité

- **Méthode** : Valeur V moyenne (HSV)
- **Plage** : 0-100 (0 = transparent, 100 = opaque)

### Densité de particules

- **Méthode** : Détection de contours (variations de luminosité)
- **Plage** : 0-100

## 🔒 Privacy & Sécurité

- ✅ **Traitement 100% local** : Aucune image n'est envoyée par défaut
- ✅ **Pas de stockage** : Les images ne sont pas sauvegardées (sauf en mémoire temporaire)
- ✅ **Option upload** : Uniquement si l'utilisateur accepte explicitement (à implémenter)

## 🚀 Intégration dans l'application

### Ajouter un bouton pour accéder à l'activité

```kotlin
val intent = Intent(this, WaterQualityActivity::class.java)
startActivity(intent)
```

### Récupérer les résultats (si besoin)

Les résultats sont affichés dans l'UI et également loggés en JSON. Pour récupérer les résultats programmatiquement, modifiez `WaterQualityActivity` pour retourner un résultat via `setResult()`.

## 📝 Limitations

1. **Contaminants invisibles** : Ne détecte pas les bactéries, virus, métaux lourds, etc.
2. **Analyse visuelle uniquement** : Basée sur l'apparence, pas sur la composition chimique
3. **Conditions d'éclairage** : Performance dépend de la qualité de l'éclairage
4. **Calibration requise** : Pour de meilleurs résultats, calibrer avec une référence
5. **Pas de mesure quantitative** : Seulement qualitative (Bonne/Moyenne/Mauvaise)

## 🔄 Améliorations futures

- [ ] Export des résultats en PDF
- [ ] Historique des analyses
- [ ] Partage des résultats
- [ ] Mode vidéo pour analyse en temps réel
- [ ] Détection de ROI automatique (verre/bouteille)
- [ ] Support de différents types d'eau (eau de pluie, eau de rivière, etc.)

## 📚 Références

- [CameraX Documentation](https://developer.android.com/training/camerax)
- [Image Processing Best Practices](https://developer.android.com/training/camera2)
- [Android Bitmap Processing](https://developer.android.com/reference/android/graphics/Bitmap)

## 📄 Licence

Ce code fait partie du projet BLOOM. Voir le fichier LICENSE pour plus de détails.

---

**Note** : Cette fonctionnalité est à des fins éducatives et de démonstration. Pour une évaluation réelle de la qualité de l'eau, consultez toujours un laboratoire certifié.

